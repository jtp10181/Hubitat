package libraries
// ~~~~~ start include jtp10181.jtpUtilsLibrary ~~~~~
//#include jtp10181.jtpUtilsLibrary
/*******************************************************************
 *******************************************************************
 ***** Utilities Library by Jeff Page (@jtp10181)
 *******************************************************************
 *******************************************************************

 Changelog:
 2023-05-18 - Added parameter value adjustment support
 2023-05-24 - Prevented check-in scheduling errors from invalid cron strings
 2023-10-25 - Reduced configVals writes; added common utility functions
 2023-11-08 - Added firmware-range support for parameter adjustments
 2024-01-28 - Updated logging setup for new and upgraded installs
 2024-06-15 - Added Z-Wave Long Range detection and range conversion helper
 2024-07-16 - Updated check-in handling for multi-target version reports
 2025-02-14 - Clearing all scheduled jobs during clearVariables / configure
 --- Reworked saving/restoring of important states during clearVariables
 --- Updated formatting and help info for 2.4.x platform
 2026-11-26 - Split from Z-Wave library; refactored parameter profiles/storage, association settings, and support info
 2026-12-08 - Added migration for legacy stored parameter values

 *******************************************************************/

import groovy.json.JsonSlurper
import groovy.transform.Field

library(
	author: 'Jeff Page (@jtp10181)',
	category: 'utilities',
	description: 'JTP Utilities Library',
	name: 'jtpUtilsLibrary',
	namespace: 'jtp10181',
	documentationLink: ''
)

/*******************************************************************
 ***** Common Functions
 *******************************************************************/

/*** Parameter Store Map Functions ***/
//Using Data (Map) instead of State Variables
@Field static Map<String, Map> configsList = new java.util.concurrent.ConcurrentHashMap()
Integer getParamStoredValue(Integer paramNum) {
	return safeToInt(paramStoredMap[paramNum], null)
}

void setParamStoredValue(Integer paramNum, Number value) {
	getParamStoredMap()  //Ensure the map is initialized
	configsList[device.id][paramNum] = value
}

Map getParamStoredMap() {
	TreeMap configsMap = configsList[device.id]
	if (configsMap == null) {
		Map configsMapRaw = [:]
		String configsRaw = device.getDataValue("configVals")
		if (configsRaw) {
			try {
				//Can parse legacy string from map.inspect() or new custom format
				String match = configsRaw.trim().replaceAll(/^\[|\]$/, '')
				configsMapRaw = match.split(',').collectEntries { it.split(':').collect { it.trim() as Integer } }
				logDebug "Loaded configVals from Map String"
			}
			catch (Exception e) {
				try {
					//TODO: REMOVE Temporary fallback from short beta run using JSON
					configsMapRaw = (new JsonSlurper().parseText(configsRaw)) as Map
					logDebug "Loaded configVals from JSON"
					runIn(2, 'setParamStoredMap')  //Save in proper format
				}
				catch (Exception e2) {
					logErr("Clearing Invalid configVals: ${configsRaw}; Map String: ${e}; JsonSlurper: ${e2}")
					device.removeDataValue("configVals")
				}
			}
		}

		//Convert the keys to Integers since they may have loaded as Strings
		configsMap = new TreeMap()
		configsMapRaw.each { key, value ->
			Integer paramNum = safeToInt(key, null)
			if (paramNum) configsMap[paramNum] = value
		}

		configsList[device.id] = configsMap
	}
	return configsMap
}

void setParamStoredMap() {
	TreeMap configsMap = getParamStoredMap()
	String configValues = configsMap.collect { key, value -> "${key}:${value}" }.join(", ")
	device.updateDataValue("configVals", configValues)
}

/*** Parameter List Functions ***/
//Rebuilds the parameter list for the current model and firmware
//paramsList Structure: MODEL:[FIRMWARE:PARAM_MAPS]
//PARAM_MAPS [num, name, title, description, size, defaultVal, options/range]
@Field static Map<String, Map<String, List>> paramsList = new java.util.concurrent.ConcurrentHashMap()
void updateParamsList() {
	logDebug "Update Params List"
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion
	Map deviceParams = getDeviceParamProfile()

	List<Map> builtParams = []
	paramDefinitions.each { String name, Map definition ->
		Integer num = deviceParams.find { paramNum, profileName -> profileName == name }?.key
		if (num == null) return // Skip parameters not in this device profile

		Map param = [name: name, num: num]
		param.putAll(definition.clone())
		if (param.options != null) { param.options = param.options.clone() }
		if (param.range) { param.range = (param.range).toString() }

		//Apply custom adjustments
		param.changes?.each { m, changes ->
			if (m == devModel) {
				param.putAll(changes)
				if (changes.options != null) { param.options = changes.options.clone() }
			}
		}
		//Don't need this anymore
		param.remove("changes")

		//Set DEFAULT (*) tag on the default
		if (param.options?.containsKey(param.defaultVal)) {
			param.options[param.defaultVal] = "${param.options[param.defaultVal]} *"
		}

		builtParams << param
	}

	//Save it to the static list
	if (paramsList[devModel] == null) paramsList[devModel] = [:]
	paramsList[devModel][firmware] = builtParams
}

//Combine parameter mappings for profiles matching this device's model and firmware
Map<Integer, String> getDeviceParamProfile() {
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion

	Map profiles = deviceFirmwareProfiles[devModel]?.profiles
	if (!profiles) return [:]

	List<Map> profilesMatch = profiles.values().findAll { Map profile ->
		firmware >= (profile.minFirmware ?: 0.0) && (profile.maxFirmware == null || firmware <= profile.maxFirmware)
	}

	Map<Integer, String> combinedProfile = [:]
	profilesMatch.each { Map profile -> combinedProfile.putAll(profileParams[profile.name]) }
	combinedProfile = combinedProfile.findAll { paramNum, paramName -> paramName != null }

	return combinedProfile
}

//Build the parameter list only when the current model/firmware entry is missing
void verifyParamsList() {
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion
	if (!paramDefinitions.settings?.fixed) { fixParamsMap() }
	if (devModel) {
		if (paramsList[devModel] == null) { updateParamsList() }
		else if (paramsList[devModel][firmware] == null) { updateParamsList() }
	}
}

//Gets full list of params
List<Map> getConfigParams() {
	//logDebug "Get Config Params"
	if (!device) return []
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion

	//Try to get device model if not set
	if (devModel) { verifyParamsList() }
	else { runInMillis(200, 'setDevModel') }
	//Bail out if unknown device
	if (!devModel || devModel == "UNK00") return []

	return paramsList[devModel][firmware]
}

//Get a single param by name or number
Map getParam(String search) {
	verifyParamsList()
	return configParams.find { it.name == search }
}
Map getParam(Number search) {
	verifyParamsList()
	return configParams.find { it.num == search }
}

//Convert Param Value if Needed
BigDecimal getParamValue(String paramName) {
	return getParamValue(getParam(paramName))
}
BigDecimal getParamValue(Map param) {
	if (param == null) return
	BigDecimal paramVal = safeToDec(settings."configParam${param.num}", param.defaultVal)

	//Reset hidden parameters to default
	if (param.hidden && settings."configParam${param.num}" != null) {
		logWarn "Resetting hidden parameter ${param.name} (${param.num}) to default ${param.defaultVal}"
		device.removeSetting("configParam${param.num}")
		paramVal = param.defaultVal
	}

	return paramVal
}

//Gets list of Association settings for the current device model
@Field static final int defaultMaxAssocNodes = 5
List<Map> getAssociationSettings() {
	if (!device) return []

	String devModel = state.deviceModel
	Map associations = deviceFirmwareProfiles[devModel]?.associations
	if (!associations) return []

	List<Map> associationList = associations.collect { Integer group, String name ->
		[group: group, name: name, maxNodes: defaultMaxAssocNodes]
	}

	return associationList
}

//Get max configured association group number
Integer getMaxAssocGroups() {
	Integer groups = associationSettings*.group.max() ?: 1
	return groups
}

Integer getMaxAssocNodes(grp) {
	return associationSettings.find { it.group == grp }?.maxNodes ?: 1
}

/*** Preference Helpers ***/
String fmtTitle(String str) {
	return "<strong>${str}</strong>"
}
String fmtDesc(String str) {
	List<Integer> version = location.hub.firmwareVersionString.tokenize('.').collect { it.toInteger() }
	if (version.size() >= 2 && (version[0] > 2 || (version[0] == 2 && version[1] >= 4))) {
		return "<div style='padding: 0px 0px 4px 6px; line-height:1.4;'>${str}</div>"
	} else {
		return "<div style='font-size: 85%; padding: 1px 0px 4px 2px;'>${str}</div>"
	}
}

String getInfoLink() {
	String text = "Community Support"
	String pkgName = ((PACKAGE ?: '') + " ${DRIVER}").trim()
	String css = """
		<style>
		.community-support {
			display: inline-flex; flex-direction: column; align-items: center;
			gap: 0px; padding: 2px 16px; border: 2px solid Crimson;
			border-radius: 6px; color: inherit; text-decoration: none; line-height: 1.2;
		}
		.community-support:hover { background-color: rgba(63, 81, 181, .12); }
		:root[data-hubitat-theme=dark] .community-support:hover { background-color: rgba(159, 168, 184, .12); }
		.community-support:hover, .community-support:focus-visible { outline: 2px solid currentColor; outline-offset: 1px; }
		.community-support .support-large { font-size: 140%; }
		.community-support .support-regular { font-size: 110%; }
		</style>""".stripIndent().trim()
	String htmlTag = """
		<a class='community-support' href='${COMM_LINK}' target='_blank' rel='noopener noreferrer'>
			<span class='support-regular'>${pkgName}</span>
			<span class='support-large'>${text}</span>
			<span class='support-regular'>v${VERSION}</span>
		</a>""".stripIndent().trim()

	return "${css}<div style='text-align:center;'>${htmlTag}</div>"
}

//Use this at top of preferences, example: input(helpInfoInput)
Map getHelpInfoInput() {
	return [name: "helpInfo", type: "hidden", title: "<div style='text-align:center;'>✦ Support Information ✦</div>", description: "<div style='padding-top:8px;'>${infoLink}</div>"]
}

//Adds fake command with support info link
command "✦ SupportInfo ✦", [[name: "${infoLink}"]]
void "✦ SupportInfo ✦"() { log.info "${infoLink}" }

Map getTimeOptionsRange(String name, Integer multiplier, List range) {
	return range.collectEntries { [(it * multiplier): "${it} ${name}${it == 1 ? '' : 's'}"] }
}

Map getBrightnessOptions() {
	Map options = [1: "1%"]
	for (x = 5; x < 100; x += 5) { options << [(x): "${x}%"] }
	options << [99: "99%"]
	return options
}

Map getRampRateOptions() {
	return getTimeOptionsRange("Second", 1, [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 20, 25, 30, 45, 60, 75, 90])
}

Map getAutoOnOffIntervalOptions() {
	Map options = [0: "Disabled"]
	options << getTimeOptionsRange("Minute", 1, [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 15, 20, 25, 30, 45])
	options << getTimeOptionsRange("Hour", 60, [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 18])
	options << getTimeOptionsRange("Day", (60 * 24), [1, 2, 3, 4, 5, 6])
	options << getTimeOptionsRange("Week", (60 * 24 * 7), [1, 2, 3, 4])
	return options
}

/*** Other Helper Functions ***/
void updateSyncingStatus(Integer delay = 2) {
	runIn(delay, 'refreshSyncStatus')
	sendEvent(name: "syncStatus", value: "Syncing...")
}

void refreshSyncStatus() {
	Integer changes = pendingChanges
	sendEvent(name: "syncStatus", value: (changes ? "${changes} Pending Changes" : "Synced"))
	if (changes == 0 && state.deviceSync) { state.remove("deviceSync") }
	setParamStoredMap()
}

boolean isCheckInDisabled() {
	if (settings.dailyUsageCheckIn != false) return false
	unschedule("doCheckIn")
	return true
}

void updateLastCheckIn() {
	Date nowDate = new Date()
	state.lastCheckInDate = convertToLocalTimeString(nowDate)

	if (isCheckInDisabled()) return
	Long lastExecuted = state.lastCheckInTime ?: 0
	Long allowedMil = 24 * 60 * 60 * 1000   //24 Hours
	if (lastExecuted + allowedMil <= nowDate.time) {
		state.lastCheckInTime = nowDate.time
		if (lastExecuted) runIn(2, 'doCheckIn')
		scheduleCheckIn()
	}
}

void scheduleCheckIn() {
	if (isCheckInDisabled()) return
	unschedule("doCheckIn")
	runIn(86340, "doCheckIn")
}

void doCheckIn() {
	if (isCheckInDisabled()) return

	scheduleCheckIn()
	String pkg = PACKAGE ?: DRIVER
	String devModel = (state.deviceModel ?: (PACKAGE ? DRIVER : "NA")) + (state.subModel ? ".${state.subModel}" : "")
	String checkUri = "http://jtp10181.gateway.scarf.sh/${pkg}/chk-${devModel}-v${VERSION}"

	try {
		httpGet(uri: checkUri, timeout: 4) { logDebug "Driver ${pkg} ${devModel} v${VERSION}" }
		state.lastCheckInTime = now()
	} catch (ignored) {}
}

Integer getPendingChanges() {
	Integer configChanges = configParams.count { param ->
		Integer paramVal = getParamValueAdj(param)
		((paramVal != null) && (paramVal != getParamStoredValue(param.num)))
	}
	Integer pendingAssocs = Math.ceil(getConfigureAssocsCmds()?.size() / 2) ?: 0
	return (!state.resyncAll ? (configChanges + pendingAssocs) : configChanges)
}

//iOS app has no way of clearing string input so workaround is to have users enter 0.
String getAssocDNIsSetting(grp) {
	String val = settings."assocDNI$grp"
	return ((val && (val.trim() != "0")) ? val : "")
}

List getAssocDNIsSettingNodeIds(grp) {
	String dni = getAssocDNIsSetting(grp)
	List nodeIds = convertHexListToIntList(dni.split(","))
	Integer maxNodes = getMaxAssocNodes(grp)

	if (dni && !nodeIds) {
		logWarn "'${dni}' is not a valid value for the 'Device Associations - Group ${grp}' setting.  All z-wave devices have a 2 character Device Network ID and if you're entering more than 1, use commas to separate them."
	}
	else if (nodeIds.size() > maxNodes) {
		logWarn "The 'Device Associations - Group ${grp}' setting contains more than ${maxNodes} IDs so some (or all) may not get associated."
	}

	return nodeIds
}

//Used with configure to reset variables
void clearVariables() {
	logWarn "Clearing state variables and data..."

	//Backup
	List saveList = ["deviceModel", "resyncAll", "deviceSync", "energyTime", "lifeline"]
	Map saveMap = state.findAll { saveList.contains(it.key) && it.value != null }

	//Clears State Variables
	state.clear()

	//Clear Config Data
	configsList[device.id] = [:]
	device.removeDataValue("configVals")
	//Clear Data from other Drivers
	device.removeDataValue("zwaveAssociationG1")
	device.removeDataValue("zwaveAssociationG2")
	device.removeDataValue("zwaveAssociationG3")

	//Clear Schedules
	unschedule()

	//Restore Saved States
	state.putAll(saveMap)
}

//Stash the model in a state variable
String setDevModel(BigDecimal firmware) {
	if (!device) return
	def devTypeId = convertIntListToHexList([safeToInt(device.getDataValue("manufacturer")), safeToInt(device.getDataValue("deviceType")), safeToInt(device.getDataValue("deviceId"))], 2)
	String devModel = deviceModelNames[devTypeId.join(":")] ?: "UNK00"
	if (!firmware) { firmware = firmwareVersion }

	state.deviceModel = devModel
	device.updateDataValue("deviceModel", devModel)
	logDebug "Set Device Info - Model: ${devModel} | Firmware: ${firmware}"

	if (devModel == "UNK00") {
		logWarn "Unknown Device USE AT YOUR OWN RISK: ${devTypeId}"
		state["*WARNING"] = "Unknown Device Model - USE AT YOUR OWN RISK!"
	} else {
		state.remove("*WARNING")
	}

	//Setup parameters if not set
	verifyParamsList()

	return devModel
}

BigDecimal getFirmwareVersion() {
	String version = device?.getDataValue("firmwareVersion")
	return ((version != null) && version.isNumber()) ? version.toBigDecimal() : 0.0
}

Boolean isLongRange() {
	Integer intDNI = device ? hubitat.helper.HexUtils.hexStringToInt(device.deviceNetworkId) : null
	return (intDNI > 255)
}

String convertToLocalTimeString(dt) {
	def timeZoneId = location?.timeZone?.ID
	if (timeZoneId) {
		return dt.format("MM/dd/yyyy hh:mm:ss a", TimeZone.getTimeZone(timeZoneId))
	} else {
		return "$dt"
	}
}

List convertIntListToHexList(intList, minBytes = 1) {
	if (!intList) return []
	return intList.collect {
		hubitat.helper.HexUtils.integerToHexString(it as Integer, minBytes).toUpperCase()
	}
}

List convertHexListToIntList(String[] hexList) {
	List<Integer> intList = []
	hexList?.each { String hex ->
		try {
			intList << Integer.parseInt(hex?.trim(), 16)
		}
		catch (NumberFormatException ignored) {}
	}
	return intList
}

Integer convertLevel(level, userLevel = false) {
	if (levelCorrection) {
		Integer brightMax = getParamValue("maximumBrightness")
		Integer brightMin = getParamValue("minimumBrightness")
		brightMax = (brightMax == 99) ? 100 : brightMax
		brightMin = (brightMin == 1) ? 0 : brightMin

		//Prevent divide by zero or negatives if max <= min somehow
		Integer brightnessRange = validateRange(brightMax - brightMin, 100, 1, 100)

		if (userLevel) {
			//This converts what the user selected into a physical level within the min/max range
			level = (brightnessRange * (level / 100)) + brightMin
			state.levelActual = level
			level = validateRange(Math.round(level), brightMax, brightMin, brightMax)
		} else {
			//This takes the true physical level and converts to what we want to show to the user
			if (Math.round(state.levelActual ?: 0) == level) {
				level = state.levelActual
			} else {
				state.levelActual = level
			}

			level = ((level - brightMin) / brightnessRange) * 100
			level = validateRange(Math.round(level), 100, 1, 100)
		}
	}
	else if (state.levelActual) {
		state.remove("levelActual")
	}

	return level
}

Integer validateRange(val, Integer defaultVal, Integer lowVal, Integer highVal) {
	Integer intVal = safeToInt(val, defaultVal)
	if (intVal > highVal) {
		return highVal
	} else if (intVal < lowVal) {
		return lowVal
	} else {
		return intVal
	}
}

Integer safeToInt(val, defaultVal = 0) {
	if ("${val}"?.isInteger())		{ return "${val}".toInteger() }
	else if ("${val}"?.isNumber())	{ return "${val}".toDouble()?.round() }
	else { return defaultVal }
}

BigDecimal safeToDec(val, defaultVal = 0, roundTo = -1) {
	BigDecimal decVal = "${val}"?.isNumber() ? "${val}".toBigDecimal() : defaultVal
	if (roundTo == 0)		{ decVal = Math.round(decVal) }
	else if (roundTo > 0)	{ decVal = decVal.setScale(roundTo, BigDecimal.ROUND_HALF_UP).stripTrailingZeros() }
	if (decVal.scale()<0)	{ decVal = decVal.setScale(0) }
	return decVal
}

Boolean isDuplicateCommand(Long lastExecuted, Long allowedMil) {
	!lastExecuted ? false : (lastExecuted + allowedMil > now())
}


/*******************************************************************
 ***** Logging Functions
 *******************************************************************/
//Logging Level Options
@Field static final Map LOG_LEVELS = [0: "Error", 1: "Warn", 2: "Info", 3: "Debug", 4: "Trace"]
@Field static final Map LOG_TIMES = [0  : "Indefinitely", 30: "30 Minutes", 60: "1 Hour", 120: "2 Hours",
									 180: "3 Hours", 360: "6 Hours", 720: "12 Hours", 1440: "24 Hours"]

/*//Command to set log level, OPTIONAL. Can be copied to driver or uncommented here
command "setLogLevel", [ [name:"Select Level*", description:"Log this type of message and above", type: "ENUM", constraints: LOG_LEVELS],
	[name:"Debug/Trace Time", description:"Timer for Debug/Trace logging", type: "ENUM", constraints: LOG_TIMES] ]
*/

//Additional Preferences
preferences {
	input name: "dailyUsageCheckIn", type: "bool", title: fmtTitle("Daily Usage Check-In"),
		description: fmtDesc("Daily check-in helps count users and devices running this driver. It sends the driver name, device model, and version; no other details are sent." +
			"<br><strong>Status:</strong>&nbsp;&nbsp;${settings?.dailyUsageCheckIn == false ? '❌ Disabled' : '✅ Enabled'}"),
		defaultValue: true

	//Logging Options
	input name: "logLevel", type: "enum", title: fmtTitle("Logging Level"),
		description: fmtDesc("Logs selected level and above"), defaultValue: 3, options: LOG_LEVELS
	input name: "logLevelTime", type: "enum", title: fmtTitle("Logging Level Time"),
		description: fmtDesc("Time to enable Debug/Trace logging"), defaultValue: 30, options: LOG_TIMES
}

//Call this function from within updated() and configure() with no parameters: checkLogLevel()
void checkLogLevel(Map levelInfo = [level: null, time: null]) {
	unschedule("logsOff")
	//Set Defaults
	if (settings.logLevel == null) {
		device.updateSetting("logLevel", [value: "3", type: "enum"])
		levelInfo.level = 3
	}
	if (settings.logLevelTime == null) {
		device.updateSetting("logLevelTime", [value: "30", type: "enum"])
		levelInfo.time = 30
	}
	//Schedule turn off and log as needed
	if (levelInfo.level == null) levelInfo = getLogLevelInfo()
	String logMsg = "Logging Level is: ${LOG_LEVELS[levelInfo.level]} (${levelInfo.level})"
	if (levelInfo.level >= 3 && levelInfo.time > 0) {
		logMsg += " for ${LOG_TIMES[levelInfo.time]}"
		runIn(60 * levelInfo.time, 'logsOff')
	}
	logInfo(logMsg)

	//Store last level below Debug
	if (levelInfo.level <= 2) state.lastLogLevel = levelInfo.level
}

//Function for optional command
void setLogLevel(String levelName, String timeName = null) {
	Integer level = LOG_LEVELS.find { levelName.equalsIgnoreCase(it.value) }.key
	Integer time = LOG_TIMES.find { timeName.equalsIgnoreCase(it.value) }.key
	Map levelInfo = getLogLevelInfo()
	if (levelInfo.level <= 2) state.lastLogLevel = levelInfo.level
	device.updateSetting("logLevel", [value: "${level}", type: "enum"])
	device.updateSetting("logLevelTime", [value: "${time}", type: "enum"])
	checkLogLevel(level: level, time: time)
}

Map getLogLevelInfo() {
	Integer level = settings.logLevel != null ? settings.logLevel as Integer : 1
	Integer time = settings.logLevelTime != null ? settings.logLevelTime as Integer : 30
	return [level: level, time: time]
}

//Legacy Support
void debugLogsOff() {
	device.removeSetting("logEnable")
	device.updateSetting("debugEnable", [value: false, type: "bool"])
}

//Current Support
void logsOff() {
	logWarn "Debug and Trace logging disabled..."
	if (logLevelInfo.level >= 3) {
		Integer lastLvl = state.lastLogLevel != null ? state.lastLogLevel as Integer : 2
		device.updateSetting("logLevel", [value: lastLvl.toString(), type: "enum"])
		logWarn "Logging Level is: ${LOG_LEVELS[lastLvl]} (${lastLvl})"
	}
}

//Logging Functions
void logErr(String msg) {
	log.error "${device.displayName}: ${msg}"
}
void logWarn(String msg) {
	if (logLevelInfo.level >= 1) log.warn "${device.displayName}: ${msg}"
}
void logInfo(String msg) {
	if (logLevelInfo.level >= 2) log.info "${device.displayName}: ${msg}"
}
void logDebug(String msg) {
	if (logLevelInfo.level >= 3) log.debug "${device.displayName}: ${msg}"
}
void logTrace(String msg) {
	if (logLevelInfo.level >= 4) log.trace "${device.displayName}: ${msg}"
}
// ~~~~~ end include jtp10181.jtpUtilsLibrary ~~~~~
