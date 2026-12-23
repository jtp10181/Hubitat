/*  
 *  Zooz ZSE11 Q Sensor
 *    - Model: ZSE11 - All Firmware (up to 2.30)
 *
 *  For Support, Information, and Updates:
 *  https://community.hubitat.com/t/zooz-sensors/81074
 *  https://github.com/jtp10181/Hubitat/tree/main/Drivers/zooz
 *

Changelog:

## [1.2.3] BETA - 2026-12-22 (@jtp10181)
  - Added missing 0-Disabled option for motion sensitivity on ZSE11, ZSE18 and ZSE70
  - Added driverVersion state and automatic configure after driver updates or changes
  - Added current firmware parameter support and improved firmware-specific settings
  - Added setParameter command for manual configuration (usb powered only devices)
  - Fixed issues with negative Lum values in certain firmware versions
  - Fixed issues with decimal input ranges (@memorsolutions)
  - Updated common library features:
    - Added a setting to disable the daily usage check-in, enabled by default
    - Updated parameter settings to use model and firmware-specific profiles

## [1.2.2] - 2024-06-28 (@jtp10181)
  - Added ZSE70 Outdoor Sensor to package
  - Fixed install sequence so device will fully configure at initial pairing
  - Update library and common code

## [1.2.0] - 2024-03-30 (@jtp10181)
  - Added ZSE43, ZSE18, and ZSE11 to HPM package
  - Updated Library code
  - Added Wake-up Interval Setting
  - Added singleThreaded flag
  - Changed some command class versions
  - Fixed decimal bug with hardware offsets on ZSE44

NOTICE: This file has been created by *Jeff Page* with some code used 
	from the original work of *Zooz* and *Kevin LaFramboise* under compliance with the Apache 2.0 License.

 *  Copyright 2022-2024 Jeff Page
 *
 *  Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 *  in compliance with the License. You may obtain a copy of the License at:
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software distributed under the License is
 *  distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and limitations under the License.
 *
*/

import groovy.transform.Field

@Field static final String VERSION = "1.2.3-beta"
@Field static final String DRIVER = "Zooz-Sensors"
@Field static final String COMM_LINK = "https://community.hubitat.com/t/zooz-sensors/81074"
@Field static final Map deviceModelNames = ["027A:0201:0006": "ZSE11"]

metadata {
	definition(
		name: "Zooz ZSE11 Q Sensor",
		namespace: "jtp10181",
		author: "Jeff Page (@jtp10181)",
		singleThreaded: true,
		importUrl: "https://raw.githubusercontent.com/jtp10181/Hubitat/main/Drivers/zooz/zooz-zse11-q-sensor.groovy"
	) {
		capability "Sensor"
		capability "MotionSensor"
		capability "IlluminanceMeasurement"
		capability "RelativeHumidityMeasurement"
		capability "TemperatureMeasurement"
		capability "Battery"
		capability "PowerSource"
		capability "TamperAlert"
		capability "Configuration"
		capability "Refresh"

		command "setPowerSource", [[name: "Select Option*", description: "Force powerSource if not detected at pairing. You *MUST* pair the device with the desired power source.", type: "ENUM", constraints: ["battery", "mains"]]]
		command "setParameter", [
			[name: "Parameter Number *", type: "NUMBER"],
			[name: "Parameter Value *", type: "NUMBER"],
			[name: "Parameter Size", description: "Size is optional for known parameters ", type: "NUMBER"]]

		//DEBUGGING
		//command "debugShowVars"

		attribute "syncStatus", "string"

		fingerprint mfr:"027A", prod:"0201", deviceId:"0006", inClusters:"0x00,0x00", controllerType: "ZWV" //Zooz ZSE11 Q Sensor
	}

	preferences {
		input(helpInfoInput)
		configParams.each { param ->
			if (!param.hidden) {
				if (param.options) {
					BigDecimal paramVal = getParamValue(param)
					input "configParam${param.num}", "enum",
						title: fmtTitle("${param.title}"),
						description: fmtDesc("• Parameter #${param.num}, Selected: ${paramVal}" + (param.description ? "<br>• ${param.description}" : '')),
						defaultValue: param.defaultVal,
						options: param.options,
						required: false
				}
				else if (param.range) {
					input "configParam${param.num}", param.dataType ?: "number",
						title: fmtTitle("${param.title}"),
						description: fmtDesc("• Parameter #${param.num}, Range: ${(param.range).toString()}, DEFAULT: ${param.defaultVal}" +
							(param.dataType == 'decimal' ? " (Decimals Allowed)" : '') + (param.description ? "<br>• ${param.description}" : '')),
						defaultValue: param.defaultVal,
						range: param.range,
						required: false
				}
			}
		}

		input "tempOffset", "decimal",
			title: fmtTitle("Temperature Offset (Driver)"),
			description: fmtDesc("• Range: -25.0..25.0, DEFAULT: 0 (Decimals Allowed)"),
			defaultValue: 0, range: "-25..25", required: false

		input "humidityOffset", "decimal",
			title: fmtTitle("Humidity Offset (Driver)"),
			description: fmtDesc("• Range: -25.0..25.0, DEFAULT: 0 (Decimals Allowed)"),
			defaultValue: 0, range: "-25..25", required: false

		input "lightOffset", "number",
			title: fmtTitle("Light/Lux Offset (Driver)"),
			description: fmtDesc("• Range: -100..100, DEFAULT: 0"),
			defaultValue: 0, range: "-100..100", required: false

		if (state.battery) {
			input "wakeUpInt", "number", defaultValue: 12, range: "1..24",
				title: fmtTitle("Wake-up Interval (hours)"),
				description: fmtDesc("How often the device will wake up to receive commands from the hub")
		}
	}
}

void debugShowVars() {
	log.warn "settings ${settings.hashCode()} ${settings}"
	log.warn "paramsList ${paramsList.hashCode()} ${paramsList}"
	log.warn "paramDefinitions ${paramDefinitions.hashCode()} ${paramDefinitions}"
	log.warn "configParams ${configParams.hashCode()} ${configParams}"
}

/*** Static Lists and Settings ***/
//Notification Events
@Field static Short EVENT_PARAM_IDLE = 0x00
@Field static Short EVENT_BURGLAR_TAMPER = 0x03
@Field static Short EVENT_BURGLAR_TAMPER_MOVED = 0x09
@Field static Short EVENT_BURGLAR_MOTION = 0x08
@Field static Short EVENT_POWER_MAINS_DISCONNECTED = 0x02
@Field static Short EVENT_POWER_MAINS_RECONNECTED = 0x03

//region *** Device Firmware Profiles ***
// A firmware version can match multiple profiles and the parameters will be combined
@Field static Map deviceFirmwareProfiles = [
	"ZSE11": [
		profiles    : [
			base: [name: 'zse11.1', minFirmware: 0.0],
			fw2 : [name: 'zse11.2', minFirmware: 2.0],
		],
		associations: [2: 'BASIC Motion']
	]
]
//endregion

//region *** Parameter Mappings ***
// These can be additive (stacked) using the firmware versions above to avoid redundancy
// Set a parameter to null to remove it from the profile (if it was in a previous profile)
@Field static Map profileParams = [
	'zse11.1': [12 : 'motionSensitivity', 13: 'motionClear', 19: 'ledMode', 32: 'batteryAlert',
				172: 'reportingFrequency', 183: 'tempThreshold', 184: 'humidityThreshold', 185: 'lightThreshold',
				18 : 'tempUnits', 14: 'basicReports', 16: 'sensorReports'],
	'zse11.2': [16 : null, 20: 'vibrationSensor', 21: 'lightVerification', 22: 'tempVerification', 23: 'humidityVerification',
				172: 'reportingFrequencyV2', 173: 'tempInterval', 174: 'humidityInterval', 175: 'lightInterval',
				201: 'tempOffsetHw', 202: 'humidOffsetHw', 203: 'lightOffsetHw'],
]
//endregion

//region *** Parameter Definitions ***
// This will determine the order they are displayed on the settings page
// Parameter numbers and firmware availability are defined in the device profiles above
@Field static Map<String, Map> paramDefinitions = [
	motionSensitivity   : [
		title      : "Motion Sensitivity",
		description: "Set motion sensitivity to minimize false alerts.",
		size       : 1, defaultVal: 6,
		options    : [0: "0 - Disabled", 1: "1 - Least Sensitive", 2: "2", 3: "3", 4: "4", 5: "5", 6: "6", 7: "7", 8: "8 - Most Sensitive"]
	],
	motionClear         : [
		title      : "Motion Clear Delay / Timeout (seconds)",
		description: "Set how long the sensor waits after the last motion event before sending a motion clear notification.",
		size       : 2, defaultVal: 30,
		range      : "10..3600"
	],
	ledMode             : [
		title      : "LED Indicator Mode",
		description: "Choose whether the LED blinks when motion is detected.",
		size       : 1, defaultVal: 1,
		options    : [1: "Motion Flash LED", 0: "LED Disabled"],
	],
	vibrationSensor     : [
		title      : "Vibration / Tamper Sensor",
		description: "Enable or disable vibration reports. When enabled, a clear report is sent 5 seconds after the last vibration event.",
		size       : 1, defaultVal: 1,
		options    : [1: "Enabled", 0: "Disabled"],
	],
	batteryAlert        : [
		title      : "Low Battery Report Level",
		description: "Set the battery percentage that triggers a low-battery report to the hub.",
		size       : 1, defaultVal: 10,
		range      : "10..50"
	],
	reportingFrequency  : [
		title      : "Reporting Interval for Metrics (hours)",
		description: "Set how often the sensor reports battery, temperature, humidity, and lux. This setting is ignored unless the reporting threshold parameters are disabled. Frequent reports may reduce battery life.",
		size       : 2, defaultVal: 4,
		range      : "1..744"
	],
	reportingFrequencyV2: [
		title      : "Reporting Interval for Battery (hours)",
		description: "Set the battery reporting interval for 800LR models.",
		size       : 2, defaultVal: 4,
		range      : "1..744"
	],
	//Temperature
	tempVerification    : [
		title      : "Temperature Check-in Frequency (seconds)",
		description: "Set how often the sensor checks ambient temperature for changes. This is not a reporting frequency setting. Set to 0 to disable temperature reports. A report is sent only when the temperature has changed by the configured threshold.",
		size       : 2, defaultVal: 60,
		range      : "0..43200"
	],
	tempInterval        : [
		title      : "Temperature Reporting Frequency (seconds)",
		description: "Set how often to send temperature reports regardless of the reporting threshold. Set to 0 to report based on threshold changes only.",
		size       : 2, defaultVal: 0,
		range      : "0..43200"
	],
	tempThreshold       : [
		title      : "Temperature Reporting Threshold",
		description: "Set the temperature change required before a report is sent. Set value to 0 to ignore changes and report based on frequency.",
		size       : 2, defaultVal: 1,
		range      : "0..14",
		dataType   : "decimal",
		conversion : [base: 10]
	],
	//Humidity
	humidityVerification: [
		title      : "Humidity Check-in Frequency (seconds)",
		description: "Set how often the sensor checks ambient humidity for changes. This is not a reporting frequency setting. Set to 0 to disable humidity reports. A report is sent only when the humidity has changed by the configured threshold.",
		size       : 2, defaultVal: 60,
		range      : "0..43200"
	],
	humidityInterval    : [
		title      : "Humidity Reporting Frequency (seconds)",
		description: "Set how often to send humidity reports regardless of the reporting threshold. Set to 0 to report based on threshold changes only.",
		size       : 2, defaultVal: 0,
		range      : "0..43200"
	],
	humidityThreshold   : [
		title      : "Humidity Change Report Trigger",
		description: "Set the humidity change in percent required before a report is sent. Set to 0 to report based on the reporting frequency instead.",
		size       : 1, defaultVal: 5,
		range      : "0..80"
	],
	//Light / Lux
	lightVerification   : [
		title      : "Light/Lux Check-in Frequency (seconds)",
		description: "Set how often the sensor checks lux for changes. This is not a reporting frequency setting. Set to 0 to disable lux reports. A report is sent only when the lux level has changed by the configured threshold.",
		size       : 2, defaultVal: 10,
		range      : "0..43200"
	],
	lightInterval       : [
		title      : "Light/Lux Reporting Frequency (seconds)",
		description: "Set how often to send lux reports regardless of the reporting threshold. Set to 0 to report based on threshold changes only.",
		size       : 2, defaultVal: 0,
		range      : "0..43200"
	],
	lightThreshold      : [
		title      : "Light/Lux Change Report Trigger",
		description: "Set the lux change required before a report is sent. Set to 0 to report based on the reporting frequency instead.",
		size       : 2, defaultVal: 50,
		range      : "0..30000"
	],
	//Offsets
	tempOffsetHw        : [
		title      : "Temperature Offset (Hardware)",
		description: "Apply a temperature reporting offset after 48 hours of use if readings remain inaccurate.",
		size       : 1, defaultVal: 0,
		range      : "-10..10",
		dataType   : "decimal",
		conversion : [base: 10]
	],
	humidOffsetHw       : [
		title      : "Humidity Offset (Hardware)",
		description: "Apply a humidity reporting offset after 48 hours of use if readings remain inaccurate.",
		size       : 1, defaultVal: 0,
		range      : "-10..10",
		dataType   : "decimal",
		conversion : [base: 10]
	],
	lightOffsetHw       : [
		title      : "Light/Lux Offset (Hardware)",
		description: "Apply a lux reporting offset after 48 hours of use if readings remain inaccurate.",
		size       : 1, defaultVal: 0,
		range      : "-100..100",
		conversion : [base: 1]
	],
	//Temp Units
	tempUnits           : [
		title      : "Temperature Units",
		description: "Choose Celsius or Fahrenheit for temperature reporting. The hub's temperature scale may override this setting.",
		size       : 1, defaultVal: 2,
		options    : [1: "Celsius (°C)", 2: "Fahrenheit (°F)"]
	],
	//Hidden Settings
	basicReports        : [
		title      : "Basic Set Reports on Motion",
		description: "Enable or disable Basic Set reports when motion is detected.",
		size       : 1, defaultVal: 0,  //This is not needed unless associations are enabled
		options    : [0: "Disabled", 1: "Enabled"],
		hidden     : true
	],
	//PARAM #15 DO NOT NEED TO SET
	//basicMode           : [
	//	title      : "Basic Set Value",
	//	description: "Select whether motion sends Basic Set 0xFF (ON) or 0x00 (OFF).",
	//	size       : 1, defaultVal: 0,
	//	options    : [0: "Motion = On", 1: "Motion = Off"],
	//	hidden     : true
	//],
	sensorReports       : [
		title      : "Binary Sensor Reports on Motion",
		description: "Enable or disable binary sensor reports when motion is detected.",
		size       : 1, defaultVal: 0,  //Disabled, not needed on Hubitat
		options    : [0: "Disabled", 1: "Enabled"],
		hidden     : true
	],
]
//endregion

/* ZSE11
CommandClassReport - class:0x22, version:1   (Application Status)
CommandClassReport - class:0x31, version:11  (Multilevel Sensor)
CommandClassReport - class:0x55, version:2   (Transport Service)
CommandClassReport - class:0x59, version:3   (Association Group Information (AGI))
CommandClassReport - class:0x5A, version:1   (Device Reset Locally)
CommandClassReport - class:0x5E, version:2   (Z-Wave Plus Info)
CommandClassReport - class:0x6C, version:1   (Supervision)
CommandClassReport - class:0x70, version:4   (Configuration)
CommandClassReport - class:0x71, version:8   (Notification)
CommandClassReport - class:0x72, version:2   (Manufacturer Specific)
CommandClassReport - class:0x73, version:1   (Powerlevel)
CommandClassReport - class:0x7A, version:5   (Firmware Update Meta Data)
CommandClassReport - class:0x80, version:1   (Battery)
CommandClassReport - class:0x84, version:2   (Wake Up)
CommandClassReport - class:0x85, version:2   (Association)
CommandClassReport - class:0x86, version:3   (Version)
CommandClassReport - class:0x87, version:3   (Indicator)
CommandClassReport - class:0x8E, version:3   (Multi Channel Association)
CommandClassReport - class:0x98, version:1   (Security 0)
CommandClassReport - class:0x9F, version:1   (Security 2)
*/

//Set Command Class Versions
@Field static final Map commandClassVersions = [
	0x31: 11,   // Sensor Multilevel (sensormultilevelv11)
	0x70: 1,    // Configuration (configurationv1)
	0x71: 8,    // Notification (notificationv8)
	0x80: 1,    // Battery (batteryv1)
	0x84: 2,    // Wakeup (wakeupv2)
	0x85: 2,    // Association (associationv2)
	0x86: 2,    // Version (versionv2)
]


/*******************************************************************
 ***** Core Functions
 *******************************************************************/
void installed() {
	logWarn "installed..."
	state.remove("resyncAll")

	initStates()
	runIn(2, 'runWakeupCmds')
	sendCommands(getRefreshCmds(), 300)
}

void deviceTypeUpdated() {
	initStates()
	logWarn "Driver Switch detected - running configure"
	logForceWakeupMessage "Driver Switch"
	configure()
}

void initStates() {
	sendEvent([name: 'tamper', value: 'clear'])
	sendEvent([name: 'motion', value: 'clear'])
	if (isZwaveListening() != null) {
		setPowerSource(isZwaveListening() ? "mains" : "battery")
	}
}

void configure() {
	logWarn "configure..."

	if (device.currentValue("powerSource", true) == null && !state.resyncAll) {
		setPowerSource(isZwaveListening() ? "mains" : "battery")
	}

	//Battery device - cannot call clearVariables() yet!
	if (state.deviceSync || state.resyncAll == null || !state.deviceModel) {
		logWarn "First Configure detected - full settings sync"
		state.resyncAll = true
	}
	else if (state.driverVersion != VERSION) {
		logWarn "Driver Upgrade detected - syncing current configuration"
		logForceWakeupMessage "Driver Upgrade"
	}
	else if (!pendingChanges) {
		logWarn "Manual Configure - full settings sync"
		logForceWakeupMessage "Manual Configure"
		state.resyncAll = true
	}
	else {
		logWarn "Pending Changes - sync pending changes only"
		logForceWakeupMessage "Pending Config Changes"
	}

	//Force Debug for 30 minutes
	if (logLevelInfo.level < 3) setLogLevel(LOG_LEVELS[3], LOG_TIMES[30])
	//Update stored driver version for comparison
	state.driverVersion = VERSION

	setSubModel()
	updateSyncingStatus(2)

	if (state.battery == false) runIn(1, 'runWakeupCmds')
}

void updated() {
	logDebug "updated..."
	checkLogLevel()   //Checks and sets scheduled turn off
	isCheckInDisabled()   //Unschedules if daily checkIn is disabled

	if (!firmwareVersion || !state.deviceModel) {
		state.resyncAll = true
		state.pendingRefresh = true
		logForceWakeupMessage "Full Configure and Refresh"
	}

	if (pendingChanges) {
		logForceWakeupMessage "Pending Configuration Changes"
	}
	else if (!state.resyncAll && !state.pendingRefresh) {
		state.remove("*INFO")
	}

	if (!getParamValue("vibrationSensor") && firmwareVersion >= 2.0) {
		device.deleteCurrentState("tamper")
	}

	updateSyncingStatus(2)

	if (state.battery == false) {
		device.deleteCurrentState("battery")
		runIn(1, 'runWakeupCmds')
	}
}

void refresh() {
	logDebug "refresh..."
	state.pendingRefresh = true
	logForceWakeupMessage "Sensor Info Refresh"

	if (state.battery == false) runIn(1, 'runWakeupCmds')
}


/*******************************************************************
 ***** Driver Commands
 *******************************************************************/
/*** Capabilities ***/

/*** Custom Commands ***/
void setPowerSource(String source) {
	sendPowerEvent(source == "mains" ? EVENT_POWER_MAINS_RECONNECTED : EVENT_POWER_MAINS_DISCONNECTED)
}

def setParameter(paramNum, value, size = null) {
	if (state.battery == true) {
		logWarn "Cannot set parameter while on battery power, device won't be listening."
		return
	}

	paramNum = safeToInt(paramNum)
	Map param = getParam(paramNum)
	if (param && !size) { size = param.size }

	if (paramNum == null || value == null || size == null) {
		logWarn "Incomplete parameter list... Syntax: setParameter(paramNum, value, size)"
		return
	}

	if (param) { state.setParam = true }
	logDebug "setParameter ( number: $paramNum, value: $value, size: $size )" + (param ? " [${param.name} - ${param.title}]" : "")
	return configSetGetCmd([num: paramNum, size: size], value as Integer)
}


/*******************************************************************
 ***** Z-Wave Reports
 *******************************************************************/
void parse(String description) {
	zwaveParse(description)

	//Update or New Install
	if (state.driverVersion != VERSION) { configure() }
}
void zwaveEvent(hubitat.zwave.commands.supervisionv1.SupervisionGet cmd, ep = 0) {
	zwaveSupervision(cmd, ep)
}

void zwaveEvent(hubitat.zwave.commands.configurationv1.ConfigurationReport cmd) {
	logTrace "${cmd}"
	updateSyncingStatus()

	Map param = getParam(cmd.parameterNumber)
	Long val = cmd.scaledConfigurationValue

	if (param) {
		//Convert scaled signed integer to unsigned
		Long sizeFactor = Math.pow(256, param.size).round()
		if (val < 0) { val += sizeFactor }

		logDebug "${param.name} - ${param.title} (#${param.num}) = ${val.toString()}"
		setParamStoredValue(param.num, val)
	} else {
		logDebug "Parameter #${cmd.parameterNumber} = ${val.toString()}"
	}

	if (param && (state.deviceSync || state.setParam)) {
		state.remove("setParam")
		String settingName = "configParam${cmd.parameterNumber}"
		if (param.options) {
			device.updateSetting(settingName, [value: val.toString(), type: "enum"])
		}
		else if (param.range) {
			BigDecimal settingVal = convertParamValue(param, val, false)
			if (param.dataType == 'decimal') {
				device.updateSetting(settingName, [value: settingVal, type: "decimal"])
			} else {
				device.updateSetting(settingName, [value: (settingVal as Long), type: "number"])
			}
		}
	}
}

void zwaveEvent(hubitat.zwave.commands.associationv2.AssociationReport cmd) {
	logTrace "${cmd}"
	updateSyncingStatus()

	Integer grp = cmd.groupingIdentifier

	if (grp == 1) {
		logDebug "Lifeline Association: ${cmd.nodeId}"
		state.lifeline = (cmd.nodeId == [zwaveHubNodeId]) ? true : false
	}
	else if (grp > 1 && grp <= maxAssocGroups) {
		String dnis = convertIntListToHexList(cmd.nodeId)?.join(", ")
		logDebug "Confirmed Group $grp Association: " + (cmd.nodeId.size() > 0 ? "${dnis} // ${cmd.nodeId}" : "None")

		if (cmd.nodeId.size() > 0) {
			if (!state.assocNodes) state.assocNodes = [:]
			state.assocNodes["$grp"] = cmd.nodeId
		} else {
			state.assocNodes?.remove("$grp" as String)
		}
		device.updateSetting("assocDNI$grp", [value: "${dnis}", type: "string"])
	}
	else {
		logDebug "Unhandled Group: $cmd"
	}
}

void zwaveEvent(hubitat.zwave.commands.batteryv1.BatteryReport cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"

	Integer batLvl = cmd.batteryLevel
	if (state.battery == false) {
		if (batLvl == 0xFF) {
			logDebug "Skipping ${cmd} | powerSource is mains"
			return
		} else {
			sendPowerEvent(EVENT_POWER_MAINS_DISCONNECTED)
		}
	}
	if (batLvl == 0xFF) {
		batLvl = 1
		logWarn "LOW BATTERY WARNING"
	}

	batLvl = validateRange(batLvl, 100, 1, 100)
	String descText = "battery level is ${batLvl}%"
	sendEventLog(name: "battery", value: batLvl, unit: "%", desc: descText, isStateChange: true)
}

void zwaveEvent(hubitat.zwave.commands.wakeupv2.WakeUpIntervalReport cmd) {
	logTrace "${cmd}"
	BigDecimal wakeHrs = safeToDec(cmd.seconds / 3600, 0, 2)
	logDebug "WakeUp Interval is $cmd.seconds seconds ($wakeHrs hours)"
	device.updateDataValue("zwWakeupInterval", "${cmd.seconds}")
}

void zwaveEvent(hubitat.zwave.commands.wakeupv2.WakeUpNotification cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"
	logDebug "WakeUp Notification Received"
	runWakeupCmds()
}

void zwaveEvent(hubitat.zwave.commands.basicv1.BasicSet cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"
	sendEventLog(name: "motion", value: (cmd.value ? "active" : "inactive"))
}

void zwaveEvent(hubitat.zwave.commands.sensormultilevelv11.SensorMultilevelReport cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"

	BigDecimal sensorValue = safeToDec(cmd.scaledSensorValue, 0)
	switch (cmd.sensorType) {
		case cmd.SENSOR_TYPE_TEMPERATURE_VERSION_1:  //0x01
			String temp = convertTemperatureIfNeeded(sensorValue, (cmd.scale ? "F" : "C"), cmd.precision)
			BigDecimal offset = safeToDec(settings?.tempOffset, 0)
			BigDecimal tempOS = safeToDec(temp, 0) + offset
			logDebug "Temperature Offset by ${offset} from ${temp} to ${tempOS}"
			sendEventLog(name: "temperature", value: (safeToDec(tempOS, 0, Math.min(cmd.precision, 1))), unit: "°${temperatureScale}")
			break
		case cmd.SENSOR_TYPE_LUMINANCE_VERSION_1:  //0x03
			//Convert scaled signed integer to unsigned
			if (sensorValue < 0) { sensorValue += Math.pow(256, cmd.size).round() }
			BigDecimal offset = safeToDec(settings?.lightOffset, 0)
			BigDecimal lightOS = sensorValue + offset
			logDebug "Light/Lux Offset by ${offset} from ${sensorValue} to ${lightOS}"
			sendEventLog(name: "illuminance", value: (Math.round(lightOS)), unit: "lx")
			break
		case cmd.SENSOR_TYPE_RELATIVE_HUMIDITY_VERSION_2:  //0x05
			BigDecimal offset = safeToDec(settings?.humidityOffset, 0)
			BigDecimal humidOS = sensorValue + offset
			logDebug "Humidity Offset by ${offset} from ${sensorValue} to ${humidOS}"
			sendEventLog(name: "humidity", value: (safeToDec(humidOS, 0, Math.min(cmd.precision, 1))), unit: "%")
			break
		default:
			logDebug "Unhandled sensorType: ${cmd}"
	}
}

void zwaveEvent(hubitat.zwave.commands.notificationv8.NotificationReport cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"
	switch (cmd.notificationType) {
		case cmd.NOTIFICATION_TYPE_BURGLAR: //Security
			sendSecurityEvent(cmd.event, cmd.eventParameter[0])
			break
		case cmd.NOTIFICATION_TYPE_POWER_MANAGEMENT: //Power Management
			sendPowerEvent(cmd.event, cmd.eventParameter[0])
			break
		default:
			logDebug "Unhandled notificationType: ${cmd}"
	}
}


/*******************************************************************
 ***** Event Senders
 *******************************************************************/
//evt = [name, value, type, unit, desc, isStateChange]
void sendEventLog(Map evt, Integer ep = 0) {
	//Set description if not passed in
	evt.descriptionText = evt.desc ?: "${evt.name} set to ${evt.value} ${evt.unit ?: ''}".trim()

	//Main Device Events
	if (device.currentValue(evt.name).toString() != evt.value.toString() || evt.isStateChange) {
		logInfo "${evt.descriptionText}"
	} else {
		logDebug "${evt.descriptionText} [NOT CHANGED]"
	}
	//Always send event to update last activity
	sendEvent(evt)
}

void sendSecurityEvent(event, parameter) {
	Boolean cleared
	Integer eventOrig = event
	//Idle Event the parameter is the event to clear
	if (event == EVENT_PARAM_IDLE) {
		event = parameter
		cleared = true
	}

	switch (event) {
		case EVENT_BURGLAR_TAMPER:
		case EVENT_BURGLAR_TAMPER_MOVED:
			sendEventLog(name: "tamper", value: (cleared ? "clear" : "detected"))
			break
		case EVENT_BURGLAR_MOTION:
			sendEventLog(name: "motion", value: (cleared ? "inactive" : "active"))
			break
		default:
			logDebug "Unhandled Security Event: ${eventOrig}, ${parameter}"
	}
}

void sendPowerEvent(event, parameter = null) {
	switch (event) {
		case EVENT_PARAM_IDLE: break  //0x00 Idle State - ignored
		case EVENT_POWER_MAINS_DISCONNECTED:  //0x02 AC mains disconnected
			sendEventLog(name: "powerSource", value: "battery")
			state.battery = true
			break
		case EVENT_POWER_MAINS_RECONNECTED:  //0x03 AC mains re-connected
			sendEventLog(name: "powerSource", value: "mains")
			device.deleteCurrentState("battery")
			state.battery = false
			break
		default:
			logDebug "Unhandled Power Management: ${event}, ${parameter}"
	}

	//Listening state should be opposite of battery state for proper operation
	if (isZwaveListening() != null && isZwaveListening() == state.battery) {
		String warning = "LISTENING STATE MISMATCH: power source should match how the device was paired or it may not work correctly."
		logWarn "${warning}"
		state["*WARNING"] = "${warning}"
	} else {
		state.remove("*WARNING")
	}
}


/*******************************************************************
 ***** Execute / Build Commands
 *******************************************************************/
List<String> getConfigureCmds() {
	logDebug "getConfigureCmds..."
	List<String> cmds = []

	Integer wakeSeconds = wakeUpInt ? wakeUpInt * 3600 : 43200
	if (state.battery && (state.resyncAll || wakeSeconds != (device.getDataValue("zwWakeupInterval") as Integer))) {
		logDebug "Setting WakeUp Interval to $wakeSeconds seconds"
		cmds << wakeUpIntervalSetCmd(wakeSeconds)
		cmds << wakeUpIntervalGetCmd()
	}
	if (state.resyncAll || !firmwareVersion || !state.deviceModel) {
		cmds << mfgSpecificGetCmd()
		cmds << versionGetCmd()
	}

	cmds += getConfigureAssocsCmds(true)

	configParams.each { param ->
		Integer paramVal = getParamValueAdj(param)
		Integer storedVal = getParamStoredValue(param.num)

		if (paramVal != null && (state.resyncAll || storedVal != paramVal)) {
			logDebug "Changing ${param.name} - ${param.title} (#${param.num}) from ${storedVal} to ${paramVal}"
			cmds += configSetGetCmd(param, paramVal)
		}
	}

	if (state.resyncAll) {
		clearVariables()
		checkLogLevel()   //Checks and sets scheduled turn off
		state.battery = (device.currentValue("powerSource", true) == "battery")
		state.driverVersion = VERSION
	}
	state.resyncAll = false

	if (cmds) updateSyncingStatus(6)

	return cmds ?: []
}

List<String> getRefreshCmds() {
	List<String> cmds = []

	cmds << wakeUpIntervalGetCmd()
	cmds << versionGetCmd()

	//Sensors
	cmds << sensorMultilevelGetCmd(SensorMultilevelGet.SENSOR_TYPE_TEMPERATURE_VERSION_1)
	cmds << sensorMultilevelGetCmd(SensorMultilevelGet.SENSOR_TYPE_LUMINANCE_VERSION_1)
	cmds << sensorMultilevelGetCmd(SensorMultilevelGet.SENSOR_TYPE_RELATIVE_HUMIDITY_VERSION_2)
	//These don't work
	//cmds << notificationGetCmd(NotificationGet.NOTIFICATION_TYPE_BURGLAR, EVENT_BURGLAR_TAMPER)
	//cmds << notificationGetCmd(NotificationGet.NOTIFICATION_TYPE_BURGLAR, EVENT_BURGLAR_MOTION)

	//Power
	cmds << notificationGetCmd(NotificationGet.NOTIFICATION_TYPE_POWER_MANAGEMENT, EVENT_POWER_MAINS_RECONNECTED)

	return cmds ?: []
}

List getConfigureAssocsCmds(Boolean logging = false) {
	List<String> cmds = []

	if (!state.lifeline || state.resyncAll) {
		if (logging) logDebug "Setting lifeline association..."
		cmds << associationSetCmd(1, [zwaveHubNodeId])
		cmds << associationGetCmd(1)
	}

	for (int i = 2; i <= maxAssocGroups; i++) {
		List<String> cmdsEach = []
		List settingNodeIds = getAssocDNIsSettingNodeIds(i)
		List currentNodeIds = state.assocNodes?.get("$i" as String) ?: []

		//Need to remove first then add in case we are at limit
		List oldNodeIds = currentNodeIds - settingNodeIds
		if (oldNodeIds) {
			if (logging) logDebug "Removing Group $i Association: ${convertIntListToHexList(oldNodeIds)} // $oldNodeIds"
			cmdsEach << associationRemoveCmd(i, oldNodeIds)
		}

		List newNodeIds = settingNodeIds - currentNodeIds
		if (newNodeIds) {
			if (logging) logDebug "Adding Group $i Association: ${convertIntListToHexList(newNodeIds)} // $newNodeIds"
			cmdsEach << associationSetCmd(i, newNodeIds)
		}

		if (cmdsEach || state.resyncAll) {
			cmdsEach << associationGetCmd(i)
			cmds += cmdsEach
		}
	}

	return cmds
}

void runWakeupCmds() {
	List<String> cmds = ["delay 0"]
	cmds << batteryGetCmd()

	//Refresh all if requested
	if (state.pendingRefresh) { cmds += getRefreshCmds() }
	//Any configuration needed
	cmds += getConfigureCmds()

	//This needs a longer delay
	cmds << "delay 2000" << wakeUpNoMoreInfoCmd()

	//Clear pending status
	state.resyncAll = false
	state.pendingRefresh = false
	state.remove("*INFO")
	setSubModel()

	sendCommands(cmds, 300)
}

private logForceWakeupMessage(msg) {
	if (state.battery == false) return
	String helpText = "You can force a wake up by holding the Z-Wave button for 3 seconds."
	logWarn "${msg} will execute the next time the device wakes up.  ${helpText}"
	state["*INFO"] = "*** ${msg} *** Waiting for device to wake up.  ${helpText}"
}

private setSubModel() {
	if (!state.subModel) {
		if (state.deviceModel == "ZSE11" && firmwareVersion >= 2.0) {
			state.subModel = "800LR"
		}
	}
}


/*******************************************************************
 ***** Required for Library
 *******************************************************************/
//These have to be added in after the fact or groovy complains
void fixParamsMap() {
	paramDefinitions.settings = [fixed: true]
}

Integer getParamValueAdj(Map param) {
	BigDecimal paramVal = getParamValue(param)
	paramVal = convertParamValue(param, paramVal, true)
	return (paramVal as Integer)
}

// Optional conversion maps the declared range to encoded values using:
// Example: range "-10..10", conversion [base: 10] maps -10..10 to 0..200.
// Example: range "1..10", conversion [base: 10, outputMin: 10] maps 1..10 to 10..100.
BigDecimal convertParamValue(Map param, Number value, boolean encode) {
	BigDecimal convertedVal = value as BigDecimal
	if (!param.conversion) return convertedVal

	def (min, max) = param.range.toString().split(/\.\./)*.toInteger()
	Integer scale = param.conversion.base as Integer
	Integer offset = param.conversion.outputMin as Integer ?: 0
	Integer encodedMax = offset + (max - min) * scale

	if (encode) {
		//Converted to whole number to send to device
		convertedVal = (offset + ((convertedVal - min) * scale)).setScale(0, BigDecimal.ROUND_HALF_UP)
		convertedVal = validateRange(convertedVal, null, offset, encodedMax)
	} else {
		//Converted to display value from encoded device value
		convertedVal = min + ((convertedVal - offset) / (scale as BigDecimal))
	}
	return convertedVal
}

// ~~~~~ start include jtp10181.zwaveDriverLibrary ~~~~~
//#include jtp10181.zwaveDriverLibrary
/*******************************************************************
 *******************************************************************
 ***** Z-Wave Driver Library by Jeff Page (@jtp10181)
 *******************************************************************
 *******************************************************************

 Changelog:
 2023-05-10 - First version used in drivers
 2023-05-12 - Adjustments to community links
 2023-05-14 - Updates for power metering
 2023-10-26 - Added some battery shortcut functions
 2024-01-28 - Added mfgSpecificReport
 2024-07-16 - Added support for multi-target version reports
 2026-11-26 - Split parameter, device/settings, scheduling, and logging helpers into jtpUtilsLibrary

 *******************************************************************/
//import groovy.transform.Field

library(
	author: "Jeff Page (@jtp10181)",
	category: "zwave",
	description: "Z-Wave Driver Library",
	name: "zwaveDriverLibrary",
	namespace: "jtp10181",
	documentationLink: ""
)

/*******************************************************************
 ***** Z-Wave Reports (COMMON)
 *******************************************************************/
//Include these in Driver
//void parse(String description) {zwaveParse(description)}
//void zwaveEvent(hubitat.zwave.commands.multichannelv3.MultiChannelCmdEncap cmd) {zwaveMultiChannel(cmd)}
//void zwaveEvent(hubitat.zwave.commands.supervisionv1.SupervisionGet cmd, ep=0) {zwaveSupervision(cmd,ep)}

void zwaveParse(String description) {
	hubitat.zwave.Command cmd = zwave.parse(description, commandClassVersions)

	if (cmd) {
		logTrace "parse: ${description} --PARSED-- ${cmd}"
		zwaveEvent(cmd)
	} else {
		logWarn "Unable to parse: ${description}"
	}

	//Update Last Activity
	updateLastCheckIn()
}

//Decodes Multichannel Encapsulated Commands
void zwaveMultiChannel(hubitat.zwave.commands.multichannelv3.MultiChannelCmdEncap cmd) {
	hubitat.zwave.Command encapsulatedCmd = cmd.encapsulatedCommand(commandClassVersions)
	logTrace "${cmd} --ENCAP-- ${encapsulatedCmd}"

	if (encapsulatedCmd) {
		zwaveEvent(encapsulatedCmd, cmd.sourceEndPoint as Integer)
	} else {
		logWarn "Unable to extract encapsulated cmd from $cmd"
	}
}

//Decodes Supervision Encapsulated Commands (and replies to device)
void zwaveSupervision(hubitat.zwave.commands.supervisionv1.SupervisionGet cmd, ep = 0) {
	hubitat.zwave.Command encapsulatedCmd = cmd.encapsulatedCommand(commandClassVersions)
	logTrace "${cmd} --ENCAP-- ${encapsulatedCmd}"

	if (encapsulatedCmd) {
		zwaveEvent(encapsulatedCmd, ep)
	} else {
		logWarn "Unable to extract encapsulated cmd from $cmd"
	}

	sendCommands(secureCmd(zwave.supervisionV1.supervisionReport(sessionID: cmd.sessionID, reserved: 0, moreStatusUpdates: false, status: 0xFF, duration: 0), ep))
}

void zwaveEvent(hubitat.zwave.commands.versionv2.VersionReport cmd) {
	logTrace "${cmd}"

	String fullVersion = String.format("%d.%02d", cmd.firmware0Version, cmd.firmware0SubVersion)
	String zwaveVersion = String.format("%d.%02d", cmd.zWaveProtocolVersion, cmd.zWaveProtocolSubVersion)
	device.updateDataValue("firmwareVersion", fullVersion)
	device.updateDataValue("protocolVersion", zwaveVersion)
	device.updateDataValue("hardwareVersion", "${cmd.hardwareVersion}")

	if (cmd.targetVersions) {
		Map tVersions = [:]
		cmd.targetVersions.each {
			tVersions[it.target] = String.format("%d.%02d", it.version, it.subVersion)
			device.updateDataValue("firmware${it.target}Version", tVersions[it.target])
		}
		logDebug "Received Version Report - Main Firmware: ${fullVersion} | Targets: ${tVersions}"
	} else {
		logDebug "Received Version Report - Firmware: ${fullVersion}"
	}

	setDevModel(new BigDecimal(fullVersion))
}

void zwaveEvent(hubitat.zwave.commands.manufacturerspecificv2.ManufacturerSpecificReport cmd) {
	logTrace "${cmd}"

	device.updateDataValue("manufacturer", cmd.manufacturerId.toString())
	device.updateDataValue("deviceType", cmd.productTypeId.toString())
	device.updateDataValue("deviceId", cmd.productId.toString())

	logDebug "fingerprint  mfr:\"${hubitat.helper.HexUtils.integerToHexString(cmd.manufacturerId, 2)}\", " +
		"prod:\"${hubitat.helper.HexUtils.integerToHexString(cmd.productTypeId, 2)}\", " +
		"deviceId:\"${hubitat.helper.HexUtils.integerToHexString(cmd.productId, 2)}\", " +
		"inClusters:\"${device.getDataValue("inClusters")}\"" +
		(device.getDataValue("secureInClusters") ? ", secureInClusters:\"${device.getDataValue("secureInClusters")}\"" : "")
}

void zwaveEvent(hubitat.zwave.Command cmd, ep = 0) {
	logDebug "Unhandled zwaveEvent: $cmd (ep ${ep}) [${getObjectClassName(cmd)}]"
}


/*******************************************************************
 ***** Z-Wave Command Shortcuts
 ********************************************************************/
import hubitat.zwave.commands.sensormultilevelv11.SensorMultilevelGet
import hubitat.zwave.commands.notificationv8.NotificationGet

//These send commands to the device either a list or a single command
void sendCommands(List<String> cmds, Long delay = 200) {
	sendHubCommand(new hubitat.device.HubMultiAction(delayBetween(cmds, delay), hubitat.device.Protocol.ZWAVE))
}

//Single Command
void sendCommands(String cmd) {
	sendHubCommand(new hubitat.device.HubAction(cmd, hubitat.device.Protocol.ZWAVE))
}

//Consolidated zwave command functions so other code is easier to read
String associationSetCmd(Integer group, List<Integer> nodes) {
	return secureCmd(zwave.associationV2.associationSet(groupingIdentifier: group, nodeId: nodes))
}

String associationRemoveCmd(Integer group, List<Integer> nodes) {
	return secureCmd(zwave.associationV2.associationRemove(groupingIdentifier: group, nodeId: nodes))
}

String associationGetCmd(Integer group) {
	return secureCmd(zwave.associationV2.associationGet(groupingIdentifier: group))
}

String mcAssociationGetCmd(Integer group) {
	return secureCmd(zwave.multiChannelAssociationV3.multiChannelAssociationGet(groupingIdentifier: group))
}

String versionGetCmd() {
	return secureCmd(zwave.versionV2.versionGet())
}

String mfgSpecificGetCmd() {
	return secureCmd(zwave.manufacturerSpecificV2.manufacturerSpecificGet())
}

String switchBinarySetCmd(Integer value, Integer ep = 0) {
	return secureCmd(zwave.switchBinaryV1.switchBinarySet(switchValue: value), ep)
}

String switchBinaryGetCmd(Integer ep = 0) {
	return secureCmd(zwave.switchBinaryV1.switchBinaryGet(), ep)
}

String switchMultilevelSetCmd(Integer value, Integer duration, Integer ep = 0) {
	return secureCmd(zwave.switchMultilevelV4.switchMultilevelSet(dimmingDuration: duration, value: value), ep)
}

String switchMultilevelGetCmd(Integer ep = 0) {
	return secureCmd(zwave.switchMultilevelV4.switchMultilevelGet(), ep)
}

String switchMultilevelStartLvChCmd(Boolean upDown, Integer duration, Integer ep = 0) {
	//upDown: false=up, true=down
	return secureCmd(zwave.switchMultilevelV4.switchMultilevelStartLevelChange(upDown: upDown, ignoreStartLevel: 1, dimmingDuration: duration), ep)
}

String switchMultilevelStopLvChCmd(Integer ep = 0) {
	return secureCmd(zwave.switchMultilevelV4.switchMultilevelStopLevelChange(), ep)
}

String meterGetCmd(meter, Integer ep = 0) {
	return secureCmd(zwave.meterV3.meterGet(scale: meter.scale), ep)
}

String meterResetCmd(Integer ep = 0) {
	return secureCmd(zwave.meterV3.meterReset(), ep)
}

String wakeUpIntervalGetCmd() {
	return secureCmd(zwave.wakeUpV2.wakeUpIntervalGet())
}

String wakeUpIntervalSetCmd(val) {
	return secureCmd(zwave.wakeUpV2.wakeUpIntervalSet(seconds: val, nodeid: zwaveHubNodeId))
}

String wakeUpNoMoreInfoCmd() {
	return secureCmd(zwave.wakeUpV2.wakeUpNoMoreInformation())
}

String batteryGetCmd() {
	return secureCmd(zwave.batteryV1.batteryGet())
}

String sensorMultilevelGetCmd(sensorType) {
	//Request as default scale and can convert when it comes back
	return secureCmd(zwave.sensorMultilevelV11.sensorMultilevelGet(scale: 0, sensorType: sensorType))
}

String notificationGetCmd(notificationType, eventType = 0, Integer ep = 0) {
	return secureCmd(zwave.notificationV8.notificationGet(notificationType: notificationType, v1AlarmType: 0, event: eventType), ep)
}

String configSetCmd(Map param, Integer value) {
	//Convert from unsigned to signed for scaledConfigurationValue
	Long sizeFactor = Math.pow(256, param.size).round()
	if (value >= sizeFactor / 2) { value -= sizeFactor }

	return secureCmd(zwave.configurationV1.configurationSet(parameterNumber: param.num, size: param.size, scaledConfigurationValue: value))
}

String configGetCmd(Map param) {
	return secureCmd(zwave.configurationV1.configurationGet(parameterNumber: param.num))
}

List configSetGetCmd(Map param, Integer value) {
	List<String> cmds = []
	cmds << configSetCmd(param, value)
	cmds << configGetCmd(param)
	return cmds
}


/*******************************************************************
 ***** Z-Wave Encapsulation
 ********************************************************************/
//Secure and MultiChannel Encapsulate
String secureCmd(String cmd) {
	return zwaveSecureEncap(cmd)
}
String secureCmd(hubitat.zwave.Command cmd, ep = 0) {
	return zwaveSecureEncap(multiChannelCmd(cmd, ep))
}

//MultiChannel Encapsulate if needed
//This is called from secureCmd, do not call directly
String multiChannelCmd(hubitat.zwave.Command cmd, ep) {
	//logTrace "multiChannelCmd: ${cmd} (ep ${ep})"
	if (ep > 0) {
		cmd = zwave.multiChannelV3.multiChannelCmdEncap(destinationEndPoint: ep).encapsulate(cmd)
	}
	return cmd.format()
}
// ~~~~~ end include jtp10181.zwaveDriverLibrary ~~~~~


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
//import groovy.transform.Field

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
