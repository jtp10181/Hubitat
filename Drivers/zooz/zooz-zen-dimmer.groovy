/*
 *  Zooz ZEN Dimmers Universal
 *    - Model: ZEN22, ZEN24 - MINIMUM FIRMWARE 3.07 (to EOL)
 *    - Model: ZEN27 - MINIMUM FIRMWARE 2.08 (to EOL)
 *    - Model: ZEN72, ZEN74, ZEN77 - All Firmware (up to 4.20 / 2.40 / 5.10)
 *
 *  For Support, Information, and Updates:
 *  https://community.hubitat.com/t/zooz-zen-switches/58649
 *  https://github.com/jtp10181/Hubitat/tree/main/Drivers/zooz
 *

 TODO: Add multichannel association support for all devices
 TODO: Pull in zwave JS settings info for any future missing settings
 TODO: Investigate if we can change the input names to the actual setting names instead of configParam#

Changelog:

## [2.0.5.3] BETA - 2026-12-28 (@jtp10181)
  - Added a Prefer Range Inputs setting for compatible configuration parameters
  - Added optional numeric ranges for timer, ramp rate, and brightness settings
  - Added deviceTypeUpdated and automatic configure after changing driver types
  - Improved migration and fallback handling for stored parameter values
  - Updated unknown-device warnings and internal warning state

## [2.0.5.2] BETA - 2026-12-08 (@jtp10181)
  - Added firmware-specific settings for newer ZEN72, ZEN74, and ZEN77 firmware
  - Added scene multi-tap, opposite-state LED color, and gamma factor settings
  - Added 3-way button scene events
  - Added migration for legacy stored parameter values
  - Added Sync Changes command to apply only out of sync preferences
  - Improved physical and digital switch event detection

## [2.0.5.1] BETA - 2026-12-04 (@jtp10181)
  - Enabled debug logging for 30 minutes after configure runs
  - Added driverVersion state and automatic configure after driver updates or changes
  - Changed Set Parameter so it will also update displayed settings
  - Updated device fingerprints to include manufacturer ID
  - Removed driver-level outbound Supervision encapsulation and retry logic (handled by Z-Wave JS)
  - Updated common library features:
    - Added setting to disable the daily usage check-in (enabled by default)
    - Updated parameter settings to use model- and firmware-specific profiles
    - Updated association settings with model-specific group names

## [2.0.4] - 2026-12-04 (@jtp10181)
  - Promoted the 2.0.3 beta changes to a main release

## [2.0.3] BETA - 2025-05-04 (@jtp10181)
  - Added singleThreaded flag
  - Updated Library and common code
  - Added option to set level to 0 when turned off
  - Added parameters 33 and 34 for ZEN7x models
  - Added descriptions to all settings from Zooz docs
  - Fixed Set Level command to work with mobile app v2
  - Fixed Set Parameter command to work with new UI
  - Updated support info link for 2.4.x platform

## [2.0.2] - 2023-12-10 (@jtp10181)
  - Set fallback log level to Info when not set yet
  - Fixed issue where not actually disabling brightness correction

## [2.0.0] - 2023-12-09 (@jtp10181)
  - Rearranged functions and merged with library code
  - Removed unnecessary association attributes
  - Deprecated the childDevices and refreshParams commands
  - Added doubleTapped events for better Button Controller support
  - Flash command now remembers last rate as default
  - Put in proper multichannel lifeline association for ZEN30
  - Fix for ZEN30 v4 firmware using different endpoint numbers
  - Added new settings for ZEN7x 10.20/10.40 base and ZEN30 800LR v4
  - Set Level Duration supports up to 7,620s (127 mins) for ZEN30 v4
  - Brightness correction disabled when included in device firmware
  - Added possible workaround for Homekit integration issues (dimmers only)
  - Added parameters 16 and 17 for ZEN21 v4.05

## [1.6.4] - 2022-12-13 (@jtp10181)
  - Added Command to set any parameter (can be used in RM)

## [1.6.3] - 2022-11-22 (@jtp10181)
  ### Changed
  - Enabled parameter 7 for ZEN72 on new firmware
  - Set Level Duration supports up to 254s for 2x/ZEN30 and 7,620s (127 mins) for 7x
  ### Fixed
  - Fixed lifeline association checking on ZEN30
  - Convert signed parameter values to unsigned
  - Fixed error when using buttons from dashboard

## [1.6.2] - 2022-08-11 (@jtp10181)
  ### Added
  - Flash capability / command
  ### Fixed
  - Race condition with configVals (now keeping copy in static var)
  - Reworked multi level commands to use last level and device duration instead of overriding it
  - Various fixes in common functions merged from other drivers
  - Removed some unnecessary code

## [1.6.0] - 2022-07-24 (@jtp10181)
  ### Changed
  - Major refactor to organize code same as sensor drivers
  - Cleaned up some logging
  ### Fixed
  - sceneReverse was using wrong firmware variable name
  - Was possible for hidden parameters to get stuck in the wrong setting
  ### Removed
  - Parameter test/hide code totally removed

## [1.5.3] - 2022-07-13 (@jtp10181)
  ### Changed
  - Extra check to make sure devModel is set
  - Minor refactoring

## [1.5.2] - 2022-07-10 (@jtp10181)
  ### Added
  - Support for multiple hardware/firmware major versions
  - Support for params 27-30 for ZEN72/74/77
  - Support for Association Group 4 (only works on some models)
  - Set deviceModel in device data (press refresh)
  ### Changed
  - Removed getParam.value and replaced with separate function
  - Adding HTML styling to the Preferences
  ### Fixed
  - Some parameters would get multiple [DEFAULT] tags added
  ### Deprecated
  - Parameter test/hide functions, not needed

## [1.5.1] - 2022-04-25 (@jtp10181)
  ### Changed
  - Description text loging enabled by default
  ### Fixed
  - Added inClusters to fingerprint so it will be selected by default
  - threeWaySwitchType options corrected between switches and dimmers
  - Parameter #7 removed from ZEN71/72 which do not have that option
  - Global (Field static) Maps defined explicitly as a ConcurrentHashMap

## [1.5.0] - 2021-11-24 (@jtp10181)
  ### Added
  - ChangeLevel capability support so level can be adjusted from button holds (Dimmers Only)
  - Warning if driver is loaded on unsupported device (including wrong type)
  ### Changed
  - Total overhaul of parameters code to make it easier to maintain
  - Changed switchMultiLevel class down to V2 as no V3 features are needed (Dimmers Only)
  ### Fixed
  - The internal lastActivityDate will only update when the device responds to the hub

## [1.4.4] - 2021-06-08 (@jtp10181)
  ### Added
  - Full supervision support for outgoing Set and Remove commands
  - Toggle to enable/disable outbound supervision encapsulation
  - Associations update with Params Refresh command so you can sync if edited elsewhere
  ### Changed
  - Code cleanup and standardized more code across drivers

## [1.4.3] - 2021-04-21 (@jtp10181)
  ### Added
  - ZEN30 Uses new custom child driver by default, falls back to Hubitat generic
  - Command to change indicator on/off settings
  - Support for ZEN73 and ZEN74
  - Support for Push, Hold, and Release commands
  ### Changed
  - Removed unnecessary capabilities
  - Renamed indicatorColor to setLED to match other Zooz drivers
  ### Fixed
  - Status Syncing... was not always updating properly

## [1.4.2] - 2021-01-31 (@jtp10181)
  ### Added
  - Command to change indicator color (can be used from Rule Machine!)
  - New method to test the params and find the ones that don't actually work
  - Command button to remove invalid parameters
  ### Changed
  - More cleanup and adding some comments
  - Consolidated parameters related commands
  - Changed ZEN30 from Multi Channel V3 to V4
  - Send events to child as parse so it can handle its own logging (ZEN30)
  - Moved Refresh Params to its own command
  ### Fixed
  - Scene reverse setting was reset to default after running configure

## [1.4.0] - 2021-01-12 (@jtp10181)
  ### Added
  - Merged some enhancements from ZEN30 back to other drivers
  - Added support for new ZEN 71/72/76/77
  - Refresh will get a full parameter report
  ### Changed
  - Scene Reverse is setting instead of hard coding into driver
  ### Fixed
  - Was running configure twice at install
  - Added initialize to the install function

## [1.3.2] - 2021-01-09 (@jtp10181) ZEN30 ONLY
  ### Added
  - Merged changes into ZEN30 ST driver and ported
  - Param number to title for easy match up to manufacturer docs
  ### Changed
  - Minor text fixes
  ### Removed
  - Flash feature was broken, use the community app

## [1.3.1] - 2020-12-29 (@jtp10181)
  ### Fixed
  - Spelling mistakes
  - Force version refresh if deviceModel is blank

## [1.3.0] - 2020-12-22 (@jtp10181)
  ### Added
  - Saving model number in deviceModel for quick access
  - Code to remove params when not available for certain models
  - Brightness Correction - to convert full range to set between min/max (dimmers only)
  ### Changed
  -  Started to unify the switch and dimmer code between models
  ### Fixed
  - Bugs with the groups associations commands
  - Refresh will actually update firmware version now
  - Comparison in SendEventIfNew to handle when value is a number

## [1.2.0] - 2020-12-18 (@jtp10181)
  ### Added
  - Added Group3 Associations
  - Added Fingerprint for ZEN23/24 (for ZEN21/22 drivers)

## [1.1.0] - 2020-12-14 (@jtp10181)
*New release of ZEN21/22/26 drivers, all 1.0.0 changes included*
  ### Added
  - Parameter 7 for associations
  - Parameter 20 for Smart Bulb Dimming (dimmers only)
  ### Fixed
  - Corrected Fingerprints for Hubitat
  - Cleaned up some parameter wording and ordering
  - Reverted Up/Down fix per Zooz (except firmware 3.01 due to a bug)

## [1.0.0] - 2020-12-10 (@jtp10181)
*ZEN27 Only, all changes rolled into other models as added*
  ### Added
  - SupervisionGet Event
  - Parameter 17 ZWave Ramp Rate (dimmers only)
  - Command to flash the light from Hubitat example driver
  ### Changed
  - Ported from ST to HE
  - Reset / synced version numbers
  - Upgraded command classes when possible
  - Debug and info logging to match Hubitat standards
  - Moved storage of config variables to Data (in a Map)
  ### Fixed
  - Some default designations to match Zooz documentation
  - Up/Down Scene labels which were reporting in reverse
  - Scene events to user proper button numbers per Zooz docs

NOTICE: This file has been modified by *Jeff Page* under compliance with
	the Apache 2.0 License from the original work of *Zooz*.

Below link is for original source (Kevin LaFramboise @krlaframboise)
https://github.com/krlaframboise/SmartThings/tree/master/devicetypes/zooz/

 *
 *  Copyright 2020-2026 Jeff Page
 *  Copyright 2020 Zooz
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

@Field static final String VERSION = "2.0.5.3-beta"
@Field static final String DRIVER = "Zooz-Dimmers"
@Field static final String COMM_LINK = "https://community.hubitat.com/t/zooz-zen-switches-dimmers-advanced/58649"
@Field static final Map deviceModelNames = [
	"027A:B112:1F1C": "ZEN22",
	"027A:B112:261C": "ZEN24",
	"027A:A000:A002": "ZEN27",
	"027A:7000:A002": "ZEN72",
	"027A:7000:A004": "ZEN74",
	"027A:7000:A007": "ZEN77"
]

metadata {
	definition(
		name: "Zooz ZEN Dimmer Advanced",
		namespace: "jtp10181",
		author: "Jeff Page (@jtp10181)",
		singleThreaded: true,
		importUrl: "https://raw.githubusercontent.com/jtp10181/hubitat/master/Drivers/zooz/zooz-zen-dimmer.groovy"
	) {
		capability "Actuator"
		capability "Switch"
		capability "SwitchLevel"
		capability "ChangeLevel"
		capability "Configuration"
		capability "Refresh"
		capability "PushableButton"
		capability "HoldableButton"
		capability "ReleasableButton"
		capability "DoubleTapableButton"
		capability "Flash"

		//Modified from default to add duration argument
		command "startLevelChange", [
			[name: "Direction*", description: "Direction for level change request", type: "ENUM", constraints: ["up", "down"]],
			[name: "Duration", type: "NUMBER", description: "Transition duration in seconds "]]

		command "syncChanges"
		command "setLED", [
			[name: "Select Color*", description: "ONLY for ZEN7x Series! ", type: "ENUM", constraints: ledColorOptions]]
		command "setLEDMode", [
			[name: "Select Mode*", description: "Sets the relevant parameter", type: "ENUM", constraints: ledModeCmdOptions]]
		command "setParameter", [
			[name: "Parameter Number *", type: "NUMBER"],
			[name: "Parameter Value *", type: "NUMBER"],
			[name: "Parameter Size", description: "Size is optional for known parameters ", type: "NUMBER"]]

		//DEBUGGING
		//command "debugShowVars"
		//command "refreshParams"

		attribute "syncStatus", "string"

		fingerprint mfr:"027A", prod:"B112", deviceId:"1F1C", inClusters:"0x5E,0x26,0x70,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x73,0x5B,0x9F,0x6C,0x7A" //Zooz ZEN22 Dimmer
		fingerprint mfr:"027A", prod:"B112", deviceId:"261C", inClusters:"0x5E,0x26,0x70,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x73,0x5B,0x9F,0x6C,0x7A" //Zooz ZEN24 Dimmer
		fingerprint mfr:"027A", prod:"A000", deviceId:"A002", inClusters:"0x5E,0x26,0x70,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x73,0x5B,0x9F,0x6C,0x7A" //Zooz ZEN27 S2 Dimmer
		fingerprint mfr:"027A", prod:"7000", deviceId:"A002", inClusters:"0x5E,0x26,0x70,0x5B,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x87,0x73,0x9F,0x6C,0x7A" //Zooz ZEN72 Dimmer
		fingerprint mfr:"027A", prod:"7000", deviceId:"A004", inClusters:"0x5E,0x26,0x70,0x5B,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x87,0x73,0x9F,0x6C,0x7A" //Zooz ZEN74 Dimmer
		fingerprint mfr:"027A", prod:"7000", deviceId:"A007", inClusters:"0x5E,0x26,0x70,0x5B,0x85,0x8E,0x59,0x55,0x86,0x72,0x5A,0x87,0x73,0x9F,0x6C,0x7A" //Zooz ZEN77 S2 Dimmer
	}

	preferences {
		input(helpInfoInput)
		configParams.each { param ->
			if (!param.hidden) {
				if (param.options && !(preferRange && param.range)) {
					Integer paramVal = getParamValue(param)
					input "configParam${param.num}", "enum",
						title: fmtTitle("${param.title}"),
						description: fmtDesc("• Parameter #${param.num}, Selected: ${paramVal}" + (param?.description ? "<br>• ${param?.description}" : '')),
						defaultValue: param.defaultVal,
						options: param.options,
						required: false
				}
				else if (param.range) {
					input "configParam${param.num}", "number",
						title: fmtTitle("${param.title}"),
						description: fmtDesc("• Parameter #${param.num}, Range: ${(param.range).toString()}, DEFAULT: ${param.defaultVal}" + (param?.description ? "<br>• ${param?.description}" : '')),
						defaultValue: param.defaultVal,
						range: param.range,
						required: false
				}
			}
		}

		if (!isLongRange()) {
			associationSettings.findAll { it.group > 1 }.each { association ->
				input "assocDNI${association.group}", "string", required: false,
					title: fmtTitle("Associations: Group ${association.group} (${association.name})"),
					description: fmtDesc("${association.name} • Supports up to ${association.maxNodes} Hex Device IDs separated by commas. Check device documentation for more information. Save as blank or 0 to clear.")
			}
		} else {
			input "assocEnabled", "hidden", title: fmtTitle("Associations Not Available"),
				description: fmtDesc("Associations are not available when device is paired in Long Range mode")
		}

		if (hardwareLevelCorrection()) {
			input "levelCorrection", "hidden",
				title: fmtTitle("Brightness Correction"),
				description: fmtDesc("This feature is implemented within the hardware and cannot be changed."),
				defaultValue: false
		} else {
			input "levelCorrection", "bool",
				title: fmtTitle("Brightness Correction"),
				description: fmtDesc("Scales brightness so the dimmer's configured minimum and maximum levels span the full 1-100% range. For example, 50% will always be halfway between those limits."),
				defaultValue: false
		}

		input "levelOff", "bool",
			title: fmtTitle("Set Level when Turned Off"),
			description: fmtDesc("When enabled, turning off the dimmer also sets its brightness level to 0%. By default, the level stays at its previous setting."),
			defaultValue: false

		input "preferRange", "bool",
			title: fmtTitle("Prefer Range Inputs"),
			description: fmtDesc("When enabled, range inputs will be shown for some settings instead of drop down menus. This allows for more precise control over the values."),
			defaultValue: false

		input "sceneReverse", "bool",
			title: fmtTitle("Scene Up-Down Reversal"),
			description: fmtDesc("If the button numbers and up/down descriptions are backwards in the scene button events change this setting to fix it"),
			defaultValue: false
	}
}

void debugShowVars() {
	log.warn "settings ${settings.hashCode()} ${settings}"
	log.warn "paramsList ${paramsList.hashCode()} ${paramsList}"
	log.warn "paramDefinitions ${paramDefinitions.hashCode()} ${paramDefinitions}"
	log.warn "configParams ${configParams.hashCode()} ${configParams}"
}

/*** Static Lists and Settings ***/
@Field static final Map ledModeCmdOptions = [0: "Default", 1: "Reverse", 2: "Off", 3: "On"]
@Field static final Map ledColorOptions = [0: "White", 1: "Blue", 2: "Green", 3: "Red"]
@Field static Map<String, Long> turningOn = new java.util.concurrent.ConcurrentHashMap()

//region *** Device Firmware Profiles ***
// A firmware version can match multiple profiles and the parameters will be combined
@Field static Map deviceFirmwareProfiles = [
	"ZEN22": [
		profiles    : [
			base : [name: 'zen22.1', minFirmware: 3.07],
			fw404: [name: 'zen22.2', minFirmware: 4.04],
		],
		associations: [2: "Basic Set", 3: "Multilevel"]
	],
	"ZEN24": [
		profiles    : [
			base : [name: 'zen24.1', minFirmware: 3.07],
			fw404: [name: 'zen24.2', minFirmware: 4.04],
		],
		associations: [2: "Basic Set"]
	],
	"ZEN27": [
		profiles    : [
			base : [name: 'zen27.1', minFirmware: 2.08],
			fw304: [name: 'zen27.2', minFirmware: 3.04],
		],
		associations: [2: "Basic Set", 3: "Multilevel"]
	],
	"ZEN72": [
		profiles    : [
			base  : [name: 'zen72.1', minFirmware: 0.0],
			// 2: 10.0 / 2.0  (added param 26)
			fw10  : [name: 'zen72.2', minFirmware: 10.0, maxFirmware: 10.99],
			fw2a  : [name: 'zen72.2', minFirmware: 2.0, maxFirmware: 9.99],
			// 3: 10.20 / 2.0  (added param 27, 28, 29, 30)
			fw1020: [name: 'zen72.3', minFirmware: 10.20, maxFirmware: 10.99],
			fw2b  : [name: 'zen72.3', minFirmware: 2.0, maxFirmware: 9.99],
			// 4: 10.30 / 2.10  (added param 7)
			fw1030: [name: 'zen72.4', minFirmware: 10.30, maxFirmware: 10.99],
			fw210 : [name: 'zen72.4', minFirmware: 2.10, maxFirmware: 9.99],
			// 5: 10.40 / 2.20 / 3.0-3.3  (added param 31, 32)
			fw1040: [name: 'zen72.5', minFirmware: 10.40, maxFirmware: 10.99],
			fw220 : [name: 'zen72.5', minFirmware: 2.20, maxFirmware: 9.99],
			// 6: 3.40  (added param 33)
			fw340 : [name: 'zen72.6', minFirmware: 3.40, maxFirmware: 9.99],
			// 7: 3.50  (added param 34)
			fw350 : [name: 'zen72.7', minFirmware: 3.50, maxFirmware: 9.99],
			// 8: 3.60  (added param 35, 36, 37)
			fw360 : [name: 'zen72.8', minFirmware: 3.60, maxFirmware: 9.99],
		],
		associations: [2: "Basic Set", 3: "Multilevel", 4: "Multilevel"]
	],
	"ZEN74": [
		profiles    : [
			base  : [name: 'zen74.1', minFirmware: 0.0],
			// 2: 1.03 / 10.0 (added param 26)
			fw103 : [name: 'zen74.2', minFirmware: 1.03],
			// 3: 10.10 / 2.10 (added params 27, 28, 29, 30)
			fw1010: [name: 'zen74.3', minFirmware: 10.10, maxFirmware: 10.99],
			fw210a: [name: 'zen74.3', minFirmware: 2.10, maxFirmware: 9.99],
			// 4: 2.10 (also adds param 32)
			fw210b: [name: 'zen74.4', minFirmware: 2.10, maxFirmware: 9.99],
			// 5: 2.20 (added param 33)
			fw220 : [name: 'zen74.5', minFirmware: 2.20, maxFirmware: 9.99],
			// 6: 2.30 (added param 34)
			fw230 : [name: 'zen74.6', minFirmware: 2.30, maxFirmware: 9.99],
			// 7: 2.40 (added param 35, 36, 37)
			fw240 : [name: 'zen74.7', minFirmware: 2.40, maxFirmware: 9.99],
		],
		associations: [2: "Basic Set", 3: "Multilevel", 4: "Multilevel"]
	],
	"ZEN77": [
		profiles    : [
			base  : [name: 'zen77.1', minFirmware: 0.0],
			// 2: 10.0 / 2.0 (added param 26)
			fw10  : [name: 'zen77.2', minFirmware: 10.0, maxFirmware: 10.99],
			fw2   : [name: 'zen77.2', minFirmware: 2.0, maxFirmware: 9.99],
			// 3: 10.20 / 2.10 / 3.0 (added params 27, 28, 29, 30)
			fw1020: [name: 'zen77.3', minFirmware: 10.20, maxFirmware: 10.99],
			fw210 : [name: 'zen77.3', minFirmware: 2.10, maxFirmware: 9.99],
			// 4: 10.30 / 2.20 / 3.10 (added param 7)
			fw1030: [name: 'zen77.4', minFirmware: 10.30, maxFirmware: 10.99],
			fw220 : [name: 'zen77.4', minFirmware: 2.20, maxFirmware: 2.99],
			fw310 : [name: 'zen77.4', minFirmware: 3.10, maxFirmware: 9.99],
			// 5: 10.40 / 2.30 / 3.20 / 4.0+ (added param 32)
			fw1040: [name: 'zen77.5', minFirmware: 10.40, maxFirmware: 10.99],
			fw230 : [name: 'zen77.5', minFirmware: 2.30, maxFirmware: 2.99],
			fw320 : [name: 'zen77.5', minFirmware: 3.20, maxFirmware: 9.99],
			// 6: 4.50 (added param 33)
			fw450 : [name: 'zen77.6', minFirmware: 4.50, maxFirmware: 9.99],
			// 7: 4.60 (added param 34)
			fw460 : [name: 'zen77.7', minFirmware: 4.60, maxFirmware: 9.99],
			// 8: 4.70 (added param 35, 36, 37)
			fw470 : [name: 'zen77.8', minFirmware: 4.70, maxFirmware: 9.99],
		],
		associations: [2: "Basic Set", 3: "Multilevel", 4: "Multilevel"]
	]
]
//endregion

//region *** Parameter Mappings ***
// These can be additive (stacked) using the firmware versions above to avoid redundancy
// Set a parameter to null to remove it from the profile (if it was in a previous profile)
@Field static Map profileParams = [
	//ZEN22 Parameters
	'zen22.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffEnabled', 4: 'autoOffInterval', 5: 'autoOnEnabled',
				6 : 'autoOnInterval', 7: 'associationReports', 8: 'powerFailure', 9: 'rampRate', 10: 'minimumBrightness',
				11: 'maximumBrightness', 12: 'doubleTapBrightness', 13: 'sceneControl', 14: 'doubleTapFunction',
				15: 'loadControl', 16: 'holdRampRate', 17: 'zwaveRampRate', 18: 'customBrightness', 19: 'threeWaySwitchType',
				20: 'smartBulbDimming', 21: 'smartBulbBehavior', 22: 'nightLight'],
	'zen22.2': [23: 'sceneMapping', 24: 'paddleProgramming'],

	//ZEN24 Parameters
	'zen24.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffEnabled', 4: 'autoOffInterval', 5: 'autoOnEnabled',
				6 : 'autoOnInterval', 7: 'associationReports', 8: 'powerFailure', 9: 'rampRate', 10: 'minimumBrightness',
				11: 'maximumBrightness', 12: 'doubleTapBrightness', 13: 'sceneControl', 14: 'doubleTapFunction',
				15: 'loadControl', 16: 'holdRampRate', 17: 'zwaveRampRate', 18: 'customBrightness', 19: 'threeWaySwitchType',
				20: 'smartBulbDimming', 21: 'smartBulbBehavior', 22: 'nightLight'],
	'zen24.2': [23: 'sceneMapping', 24: 'paddleProgramming'],

	//ZEN27 Parameters
	'zen27.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffEnabled', 4: 'autoOffInterval', 5: 'autoOnEnabled',
				6 : 'autoOnInterval', 7: 'associationReports', 8: 'powerFailure', 9: 'rampRate', 10: 'minimumBrightness',
				11: 'maximumBrightness', 12: 'doubleTapBrightness', 13: 'sceneControl', 14: 'doubleTapFunction',
				15: 'loadControl', 16: 'holdRampRate', 17: 'zwaveRampRate', 18: 'customBrightness', 20: 'smartBulbDimming',
				21: 'smartBulbBehavior', 22: 'nightLight'],
	'zen27.2': [23: 'sceneMapping', 24: 'paddleProgramming'],

	//ZEN72 Parameters
	'zen72.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffInterval', 5: 'autoOnInterval', 8: 'powerFailure',
				9 : 'rampRate', 10: 'minimumBrightness', 11: 'maximumBrightness', 12: 'doubleTapBrightness7x', 13: 'sceneControl',
				15: 'loadControl', 16: 'holdRampRate', 18: 'customBrightness', 19: 'threeWaySwitchType', 20: 'smartBulbDimming',
				21: 'smartBulbBehavior', 22: 'nightLight', 23: 'ledColor', 24: 'ledBrightness', 25: 'singleTapUp'],
	'zen72.2': [26: 'paddleProgramming'],
	'zen72.3': [9: 'rampRateOn', 27: 'rampRateOff', 28: 'zwaveRampRateOn', 29: 'zwaveRampRateOff', 30: 'remoteZWaveDim'],
	'zen72.4': [7: 'associationReports'],
	'zen72.5': [31: 'sceneControl3w', 32: 'ledFlash'],
	'zen72.6': [33: 'switchMode'],
	'zen72.7': [34: 'basicCustomBrightness'],
	'zen72.8': [35: 'sceneMultiTap', 36: 'ledColorOpposite', 37: 'gammaFactor'],

	//ZEN74 Parameters
	'zen74.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffInterval', 5: 'autoOnInterval', 7: 'associationReports',
				8 : 'powerFailure', 9: 'rampRate', 10: 'minimumBrightness', 11: 'maximumBrightness', 12: 'doubleTapBrightness7x',
				13: 'sceneControl', 15: 'loadControl', 16: 'holdRampRate', 18: 'customBrightness', 20: 'smartBulbDimming',
				21: 'smartBulbBehavior', 22: 'nightLight', 23: 'ledColor', 24: 'ledBrightness', 25: 'singleTapUp'],
	'zen74.2': [26: 'paddleProgramming'],
	'zen74.3': [9: 'rampRateOn', 27: 'rampRateOff', 28: 'zwaveRampRateOn', 29: 'zwaveRampRateOff', 30: 'remoteZWaveDim'],
	'zen74.4': [32: 'ledFlash'],
	'zen74.5': [33: 'switchMode'],
	'zen74.6': [34: 'basicCustomBrightness'],
	'zen74.7': [35: 'sceneMultiTap', 36: 'gammaFactor', 37: 'ledColorOpposite'],

	//ZEN77 Parameters
	'zen77.1': [1 : 'paddleControl', 2: 'ledMode', 3: 'autoOffInterval', 5: 'autoOnInterval', 8: 'powerFailure',
				9 : 'rampRate', 10: 'minimumBrightness', 11: 'maximumBrightness', 12: 'doubleTapBrightness7x', 13: 'sceneControl',
				15: 'loadControl', 16: 'holdRampRate', 18: 'customBrightness', 20: 'smartBulbDimming', 21: 'smartBulbBehavior',
				22: 'nightLight', 23: 'ledColor', 24: 'ledBrightness', 25: 'singleTapUp'],
	'zen77.2': [26: 'paddleProgramming'],
	'zen77.3': [9: 'rampRateOn', 27: 'rampRateOff', 28: 'zwaveRampRateOn', 29: 'zwaveRampRateOff', 30: 'remoteZWaveDim'],
	'zen77.4': [7: 'associationReports'],
	'zen77.5': [32: 'ledFlash'],
	'zen77.6': [33: 'switchMode'],
	'zen77.7': [34: 'basicCustomBrightness'],
	'zen77.8': [35: 'sceneMultiTap', 36: 'gammaFactor', 37: 'ledColorOpposite'],
]
//endregion

//region *** Parameter Definitions ***
// This will determine the order they are displayed on the settings page
// Parameter numbers and firmware availability are defined in the device profiles above
// Secondary definitions can be created with a unique key and then define the name within
// This is useful if a parameter has totally different descriptions or options for different models
@Field static Map<String, Map> paramDefinitions = [
	paddleControl        : [
		title      : "Paddle Orientation",
		description: "Choose if you want the upper paddle to turn the light on or turn the light off when tapped.",
		size       : 1, defaultVal: 0,
		options    : [0: "Normal", 1: "Reverse", 2: "Toggle Mode"]
	],
	ledMode              : [
		title      : "LED Indicator",
		description: "Choose if you want the LED indicator to turn on when the dimmer (light) is on or off, or if you want it to remain on or off at all times.",
		size       : 1, defaultVal: 0,
		options    : [0: "LED On When Switch Off", 1: "LED On When Switch On", 2: "LED Always Off", 3: "LED Always On"],
		changes    : [ZEN73: [defaultVal: 2], ZEN74: [defaultVal: 2]]
	],
	ledColor             : [
		title      : "LED Indicator Color",
		description: "Choose the color of the LED indicator.",
		size       : 1, defaultVal: 1,
		options    : [:] // ledColorOptions
	],
	ledColorOpposite     : [
		title      : "LED Indicator Multi-Color",
		description: "Choose the color of the LED indicator in opposite switch state (instead of LED being off) when the LED indicator mode (parameter 2) is set to values 0 or 1.",
		size       : 1, defaultVal: 0,
		options    : [0: "Off", 1: "White", 2: "Blue", 3: "Green", 4: "Red"]
	],
	ledBrightness        : [
		title      : "LED Indicator Brightness",
		description: "Choose the LED indicator's brightness level.",
		size       : 1, defaultVal: 1,
		options    : [0: "Bright (100%)", 1: "Medium (60%)", 2: "Low (30%)"]
	],
	ledFlash             : [
		title      : "LED Indicator Flash On Changes",
		description: "Choose if the LED should flash whenever a parameter is adjusted on the device to confirm the change.",
		size       : 1, defaultVal: 0,
		options    : [0: "Flash Enabled", 1: "Flash Disabled"]
	],
	autoOffEnabled       : [
		title  : "Auto Turn-Off Timer Enabled",
		size   : 1, defaultVal: 0,
		options: [0: "Disabled", 1: "Enabled"],
		hidden : true
	],
	autoOffInterval      : [
		title      : "Auto Turn-Off Timer",
		description: "Auto-off timer will automatically turn the dimmer off after x minutes once it has been turned on.",
		size       : 4, defaultVal: 0,
		range      : "0..65535",
		options    : [:] // autoOnOffIntervalOptions
	],
	autoOnEnabled        : [
		title  : "Auto Turn-On Timer Enabled",
		size   : 1, defaultVal: 0,
		options: [0: "Disabled", 1: "Enabled"],
		hidden : true
	],
	autoOnInterval       : [
		title      : "Auto Turn-On Timer",
		description: "Auto-on timer will automatically turn the dimmer on after x minutes once it has been turned off.",
		size       : 4, defaultVal: 0,
		range      : "0..65535",
		options    : [:] // autoOnOffIntervalOptions
	],
	powerFailure         : [
		title      : "Status After Power Failure",
		description: "Set the on off status for the switch after power failure.",
		size       : 1, defaultVal: 2,
		options    : [2: "Restores Prior Status", 0: "Always Off once restored", 1: "Always On once restored"]
	],
	rampRate             : [
		title      : "Physical Ramp Rate",
		description: "Sets the physical fade-in/fade-out speed for manual on/off taps, in seconds, to reach full brightness or turn off.",
		size       : 1,
		defaultVal : 1,
		range      : "0..99",
		options    : [0: "Instant On/Off"], // rampRateOptions
	],
	rampRateOn           : [
		name       : "rampRate",
		title      : "Physical Ramp Rate ON",
		description: "Sets the physical fade-in speed when the top paddle is pressed, in seconds, to reach full brightness.",
		size       : 1, defaultVal: 0,
		range      : "0..99",
		options    : [0: "Instant On"], // rampRateOptions
	],
	rampRateOff          : [
		title      : "Physical Ramp Rate OFF",
		description: "Sets the physical fade-out speed when the bottom paddle is pressed, in seconds, to turn off.",
		size       : 1, defaultVal: 2,
		range      : "0..99",
		options    : [0: "Instant Off"] // rampRateOptions
	],
	holdRampRate         : [
		title      : "Dimming Speed",
		description: "Set the number of seconds it takes to get from 0% to 100% brightness when pressing and holding the paddle (physical dimming).",
		size       : 1, defaultVal: 5,
		range      : "1..99",
		options    : [:] // rampRateOptions
	],
	zwaveRampRate        : [
		title      : "Z-Wave Ramp Rate (Dimming Speed)",
		description: "Choose if you want to set the Z-Wave ramp rate independently of the physical ramp rate or if you want them to match.",
		size       : 1, defaultVal: 1,
		options    : [1: "Z-Wave Can Set", 0: "Match Physical"]
	],
	switchMode           : [
		title      : "On/Off Switch Mode",
		description: "Convert the dimmer to an on off switch. When enabled, the dimmer will behave as a switch without the ability to dim. All ramp rates will be set to instant ON/OFF and the brightness level will locked at 99%.",
		size       : 1, defaultVal: 0,
		options    : [0: "Disabled", 1: "Enabled"]
	],
	minimumBrightness    : [
		title      : "Minimum Brightness",
		description: "Set the minimum brightness level (in %) for your dimmer. You won't be able to dim the light below the set value.",
		size       : 1, defaultVal: 1,
		range      : "1..99",
		options    : [:] // brightnessOptions
	],
	maximumBrightness    : [
		title      : "Maximum Brightness",
		description: "Set the maximum brightness level (in %) for your dimmer. You won't be able to add brightness to the light beyond the set value.",
		size       : 1, defaultVal: 99,
		range      : "1..99",
		options    : [:] // brightnessOptions
	],
	gammaFactor          : [
		title      : "Gamma Factor",
		description: "The gamma factor in a dimmer setting defines how the output brightness responds to input control changes, shaping the perceived light intensity. A higher gamma makes dimming more gradual at low levels, while a lower gamma results in a more linear or abrupt transition.",
		size       : 1, defaultVal: 10,
		range      : "10..50",
		options    : [10: "1.0", 11: "1.1", 12: "1.2", 13: "1.3", 14: "1.4", 15: "1.5", 16: "1.6", 17: "1.7", 18: "1.8", 19: "1.9",
					  20: "2.0", 21: "2.1", 22: "2.2", 23: "2.3", 24: "2.4", 25: "2.5", 26: "2.6", 27: "2.7", 28: "2.8", 29: "2.9",
					  30: "3.0", 31: "3.1", 32: "3.2", 33: "3.3", 34: "3.4", 35: "3.5", 36: "3.6", 37: "3.7", 38: "3.8", 39: "3.9",
					  40: "4.0", 41: "4.1", 42: "4.2", 43: "4.3", 44: "4.4", 45: "4.5", 46: "4.6", 47: "4.7", 48: "4.8", 49: "4.9", 50: "5.0"]
	],
	doubleTapBrightness  : [
		title      : "Double Tap Up",
		description: "Choose what you'd like the dimmer to do when you double-tap the upper paddle.",
		size       : 1, defaultVal: 0,
		options    : [0: "Full Brightness (100%)", 1: "Maximum Brightness Parameter"],
	],
	doubleTapBrightness7x: [
		name       : "doubleTapBrightness",
		title      : "Double Tap Up",
		description: "Choose what you'd like the dimmer to do when you double-tap the upper paddle.",
		size       : 1, defaultVal: 0,
		options    : [0: "Full Brightness (100%)", 1: "Custom Brightness Parameter", 2: "Maximum Brightness Parameter", 3: "Disabled"],
	],
	doubleTapFunction    : [
		title      : "Double Tap Up Function",
		description: "Enable or disable the double tap function and assign brightness level to single tap. 2x = Double Tap, 1x = Single Tap",
		size       : 1, defaultVal: 0,
		options    : [0: "2x Full/Max Brightness Enabled", 1: "2x Disabled, 1x Last Brightness (or Custom)", 2: "2x Disabled, 1x Full/Max Brightness"]
	],
	singleTapUp          : [
		title      : "Single Tap Up",
		description: "Choose what you'd like the dimmer to do when you tap the upper paddle once.",
		size       : 1, defaultVal: 0,
		options    : [0: "Last Brightness Level", 1: "Custom Brightness Parameter", 2: "Maximum Brightness Parameter", 3: "Full Brightness (100%)"]
	],
	customBrightness     : [
		title      : "Physical Custom Brightness On",
		description: "Set the custom brightness level (or leave the last brightness level) for single tap and double tap (see params 12 and 25).",
		size       : 1, defaultVal: 0,
		range      : "0..99",
		options    : [0: "Last Brightness Level"] // brightnessOptions
	],
	basicCustomBrightness: [
		title      : "Basic Set Custom Brightness On",
		description: "Set custom brightness for Basic Set ON commands when triggered by another device by direct association.",
		size       : 1, defaultVal: 0,
		range      : "0..99",
		options    : [0: "Last Brightness Level"] // brightnessOptions
	],
	nightLight           : [
		title      : "Night Light Brightness",
		description: "Set the brightness level the dimmer will turn on to, when off and the lower paddle is held DOWN for 3 seconds.",
		size       : 1, defaultVal: 20,
		range      : "0..99",
		options    : [0: "Disabled"] // brightnessOptions
	],
	sceneControl         : [
		title      : "Scene Control Events",
		description: "Enable scene control functionality for quick push and multi-tap triggers.",
		size       : 1, defaultVal: 0,
		options    : [0: "Disabled", 1: "Enabled"]
	],
	sceneMultiTap        : [
		title      : "Scene Control Multi-Tap",
		description: "Disable multi-tap scene control so that only single taps report via central scene.",
		size       : 1, defaultVal: 0,
		options    : [0: "Enabled", 1: "Disabled"]
	],
	sceneControl3w       : [
		title      : "Scene Control Events From 3-Way",
		description: "Enable scene control functionality from a mechanical switch connected in a direct 3-way",
		size       : 1, defaultVal: 0,
		options    : [0: "Disabled", 1: "Enabled"]
	],
	loadControl          : [
		title      : "Load Control (Smart Bulb Mode)",
		description: "Enable or disable physical and Z-Wave on/off control. Disable both physical paddle and Z-Wave control for smart bulbs (use central scene triggers). Scene control and other functionality will still be available from paddles.",
		size       : 1, defaultVal: 1,
		options    : [1: "Enable Paddle and Z-Wave", 0: "Disable Paddle Control", 2: "Disable Paddle and Z-Wave Control"]
	],
	smartBulbBehavior    : [
		title      : "Disabled Load Behavior",
		description: "Set reporting behavior for disabled physical control of the load connected to the dimmer (smart bulb mode).",
		size       : 1, defaultVal: 0,
		options    : [0: "Reports Status & Changes LED", 1: "Doesn't Report Status or Change LED"]
	],
	smartBulbDimming     : [
		title      : "Multilevel Dimming Reports",
		description: "Choose how you'd like the dimmer to report when paddles are tapped and held and physical / Z-Wave control is enabled or disabled. **See Documentation for more details**",
		size       : 1, defaultVal: 0,
		options    : [0: "Each Brightness Level", 1: "Final Brightness Only"]
	],
	threeWaySwitchType   : [
		title      : "3-Way Switch Type",
		description: "Choose the type of 3-way switch you want to use with this dimmer.",
		size       : 1, defaultVal: 0,
		options    : [0: "Toggle On/Off Switch", 1: "Toggle On/Off with 2x/3x Shortcuts", 2: "Momentary Switch", 3: "Momentary with 2x/Hold Shortcuts"]
	],
	paddleProgramming    : [
		title      : "Paddle Programming",
		description: "Set programming functionality on the switch paddles. If this setting is disabled, then inclusion, exclusion, smart bulb mode no longer work when switch paddles are activated (factory reset and scene control will still work). This allows 3x tap to work better.",
		size       : 1, defaultVal: 0,
		options    : [0: "Enabled", 1: "Disabled"]
	],
	zwaveRampRateOn      : [
		title      : "Z-Wave Ramp Rate ON",
		description: "Adjust the ramp rate ON for your dimmer when controlled with Z-Wave for a smooth fade-in effect (in seconds).",
		size       : 1, defaultVal: 255,
		options    : [255: "Match Physical", 0: "Instant On"] // rampRateOptions
	],
	zwaveRampRateOff     : [
		title      : "Z-Wave Ramp Rate OFF",
		description: "Adjust the ramp rate OFF for your dimmer when controlled with Z-Wave for a smooth fade-out effect (in seconds).",
		size       : 1, defaultVal: 255,
		options    : [255: "Match Physical", 0: "Instant Off"] // rampRateOptions
	],
	remoteZWaveDim       : [
		title      : "Remote Z-Wave Dimming Duration",
		description: "Number of seconds it takes to get from 0% to 100% brightness on dimmers and smart bulbs directly associated in Groups 3 and 4.",
		size       : 1, defaultVal: 5,
		range      : "1..99",
		options    : [:] // rampRateOptions
	],
	associationReports   : [
		title      : "Association Reports",
		description: "Choose physical and Z-Wave triggers for the dimmer to send a status change report to the associated devices. See manual for details.",
		size       : 1, defaultVal: 15,
		options    : [
			0 : "0: None", 1: "1: Physical Tap On ZEN Only", 2: "2: Physical Tap On 3-Way Switch Only", 3: "3: Physical On ZEN / 3-Way Switch",
			4 : "4: Z-Wave Command From Hub", 5: "5: Physical On ZEN / Z-Wave Command", 6: "6: Physical On 3-Way Switch / Z-Wave Command",
			7 : "7: Physical On ZEN / 3-Way Switch / Z-Wave Command", 8: "8: Timer Only", 9: "9: Physical On ZEN / Timer",
			10: "10: Physical On 3-Way Switch / Timer", 11: "11: Physical On ZEN / 3-Way Switch / Timer", 12: "12: Z-Wave Command From Hub / Timer",
			13: "13: Physical On ZEN / Z-Wave Command / Timer", 14: "14: Physical On ZEN / 3-Way Switch / Z-Wave Command / Timer",
			15: "15: All Of The Above"
		]
	],
	//Hidden Settings to set Defaults
	sceneMapping         : [
		title  : "Central Scene Mapping",
		size   : 1, defaultVal: 0,
		options: [0: "Up is Scene 2, Down is Scene 1", 1: "Up is Scene 1, Down is Scene 2"],
		hidden : true
	]
]
//endregion

//Set Command Class Versions
@Field static final Map commandClassVersions = [
	0x26: 2,    // Switch Multilevel (switchmultilevelv2) (4)
	0x5B: 3,    // CentralScene (centralscenev3)
	0x6C: 1,    // Supervision (supervisionv1)
	0x70: 1,    // Configuration (configurationv1)
	0x72: 2,    // ManufacturerSpecific
	0x85: 2,    // Association (associationv2)
	0x86: 2,    // Version (versionv2)
	0x8E: 3,    // Multi Channel Association (multichannelassociationv3)
]


/*******************************************************************
 ***** Core Functions
 *******************************************************************/
void installed() {
	logWarn "installed..."
	state.remove("resyncAll")
	initStates()
}

void deviceTypeUpdated() {
	initStates()
	logWarn "Driver Switch detected - running configure"
	configure()
}

void initStates() {
}

void configure() {
	logWarn "configure..."
	sendEvent(name: "numberOfButtons", value: 10)

	if (state.deviceSync || state.resyncAll == null || !state.deviceModel) {
		logWarn "First Configure detected - full settings sync"
		clearVariables()
		state.resyncAll = true
	}
	else if (state.driverVersion != VERSION) {
		logWarn "Driver Upgrade detected - syncing current configuration"
	}
	else if (!pendingChanges) {
		logWarn "Manual Configure - full settings sync"
		clearVariables()
		state.resyncAll = true
	}
	else {
		logWarn "Pending Changes - sync pending changes only"
	}

	//Force Debug for 30 minutes
	if (logLevelInfo.level < 3) setLogLevel(LOG_LEVELS[3], LOG_TIMES[30])
	//Update stored driver version for comparison
	state.driverVersion = VERSION

	updateSyncingStatus(8)
	runIn(1, 'executeRefreshCmds')
	runIn(4, 'executeConfigureCmds')
}

void updated() {
	logDebug "updated..."
	checkLogLevel()   //Checks and sets scheduled turn off
	isCheckInDisabled()   //Unschedules if daily checkIn is disabled

	runIn(1, 'executeConfigureCmds')
}

void refresh() {
	logDebug "refresh..."
	executeRefreshCmds()
}


/*******************************************************************
 ***** Driver Commands
 *******************************************************************/
/*** Capabilities ***/
def on() {
	logDebug "on..."
	flashStop()
	if (turningOn[device.id] > now()) {
		logWarn "on() blocked, already adjusting"
		return
	}
	return getOnOffCmds(0xFF)
}

def off() {
	logDebug "off..."
	flashStop()
	return getOnOffCmds(0x00)
}

def setLevel(level, duration = null) {
	logDebug "setLevel($level, $duration)..."
	turningOn[device.id] = now() + 1000
	return getSetLevelCmds(level, duration)
}

def startLevelChange(direction, duration = null) {
	Boolean upDown = (direction == "down") ? true : false
	Integer durationVal = validateRange(duration, getParamValue("holdRampRate") as Integer, 0, 127)
	logDebug "startLevelChange($direction) for ${durationVal}s"

	List<String> cmds = [switchMultilevelStartLvChCmd(upDown, durationVal)]

	return delayBetween(cmds)
}

def stopLevelChange() {
	logDebug "stopLevelChange()"
	return switchMultilevelStopLvChCmd()
}

//Button commands required with capabilities
void push(buttonId) { sendBasicButtonEvent(buttonId, "pushed") }
void hold(buttonId) { sendBasicButtonEvent(buttonId, "held") }
void release(buttonId) { sendBasicButtonEvent(buttonId, "released") }
void doubleTap(buttonId) { sendBasicButtonEvent(buttonId, "doubleTapped") }

//Flashing Capability
void flash(rateToFlash = null) {
	if (!rateToFlash) rateToFlash = state.flashRate
	//Min rate of 750ms sec, max of 30s
	rateToFlash = validateRange(rateToFlash, 1500, 750, 30000)
	Integer maxRun = 30 * 60 //30 Minutes
	state.flashNext = (device.currentValue("switch") == "on" ? "off" : "on")
	state.flashRate = rateToFlash

	logInfo "Flashing started with rate of ${rateToFlash}ms"

	//Start the flashing
	runIn(maxRun, 'flashStop', [data: true])
	flashHandler(rateToFlash)
}

void flashStop(Boolean turnOn = false) {
	if (state.flashNext != null) {
		logInfo "Flashing stopped..."
		unschedule("flashHandler")
		unschedule("flashStop")
		state.remove("flashNext")
		if (turnOn) { runIn(1, 'on') }
	}
}

void flashHandler(Integer rateToFlash) {
	if (state.flashNext == "on") {
		logDebug "Flash On"
		state.flashNext = "off"
		runInMillis(rateToFlash, 'flashHandler', [data: rateToFlash])
		sendCommands(getSetLevelCmds(0xFF, 0))
	}
	else if (state.flashNext == "off") {
		logDebug "Flash Off"
		state.flashNext = "on"
		runInMillis(rateToFlash, 'flashHandler', [data: rateToFlash])
		sendCommands(getSetLevelCmds(0x00, 0))
	}
}


/*** Custom Commands ***/
void setLED(String colorName) {
	Map param = getParam("ledColor")

	if (param?.num && state.deviceModel ==~ /ZEN7\d/) {
		Short paramVal = ledColorOptions.find { colorName.equalsIgnoreCase(it.value) }.key
		logDebug "Indicator Color Value [${colorName} : ${paramVal}]"
		//Set the Preference to match new setting, then send command to device
		device.updateSetting("configParam${param.num}", [value: paramVal.toString(), type: "enum"])
		sendCommands(configSetGetCmd(param, paramVal))
	} else {
		logWarn "Indicator Color can only be changed on ZEN7x models"
	}
}

void setLEDMode(String modeName) {
	Map param = getParam("ledMode")

	if (param?.num) {
		Short paramVal = ledModeCmdOptions.find { modeName.equalsIgnoreCase(it.value) }.key
		logDebug "Indicator Value [${modeName} : ${paramVal}]"
		//Set the Preference to match new setting, then send command to device
		device.updateSetting("configParam${param.num}", [value: paramVal.toString(), type: "enum"])
		sendCommands(configSetGetCmd(param, paramVal))
	} else {
		logWarn "There is No LED Indicator Parameter Found for this model"
	}
}

void refreshParams() {
	List<String> cmds = []
	for (int i = 1; i <= maxAssocGroups; i++) {
		//cmds << associationGetCmd(i)
		cmds << mcAssociationGetCmd(i)
	}

	configParams.each { param ->
		cmds += configGetCmd(param)
	}

	if (cmds) sendCommands(cmds)
}

void syncChanges() {
	Integer syncCounter = 0
	logInfo "Checking for parameters that need to be synced"

	configParams.each { param ->
		Integer paramVal = getParamValueAdj(param)
		Integer storedVal = getParamStoredValue(param.num)

		if (paramVal != null && storedVal != paramVal) {
			String paramOptName = param.options?.get(paramVal) ?: ''
			String storedOptName = param.options?.get(storedVal) ?: ''
			if (paramOptName) paramOptName = " (${paramOptName})"
			if (storedOptName) storedOptName = " (${storedOptName})"
			logInfo "${param.title} (#${param.num} ${param.name}); Preferences Value: ${paramVal}${paramOptName} ---> Device Value: ${storedVal}${storedOptName}"
			syncCounter++
		}
	}
	if (syncCounter > 0) {
		logInfo "Syncing (${syncCounter}) parameters using their preferences values"
	} else {
		logInfo "All Parameters are in Sync"
	}

	runIn(1, 'executeConfigureCmds')
}

def setParameter(paramNum, value, size = null) {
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
void zwaveEvent(hubitat.zwave.commands.multichannelv3.MultiChannelCmdEncap cmd) {
	zwaveMultiChannel(cmd)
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
		String settingType = device.getSettingType(settingName) ?: (param.options ? "enum" : "number")

		Object settingVal
		switch (settingType) {
			case "number": settingVal = (val as Long); break
			case "decimal": settingVal = (val as BigDecimal); break
			default: settingVal = val.toString()
		}
		device.updateSetting(settingName, [value: settingVal, type: settingType])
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
		device.updateSetting("assocDNI$grp", [value: dnis.toString(), type: "string"])
	}
	else {
		logDebug "Unhandled Group: $cmd"
	}
}

void zwaveEvent(hubitat.zwave.commands.multichannelassociationv3.MultiChannelAssociationReport cmd) {
	logTrace "${cmd}"
	updateSyncingStatus()

	Integer grp = cmd.groupingIdentifier

	List nodes = cmd.nodeId
	List nodesHex = convertIntListToHexList(cmd.nodeId)

	List mcNodes = []
	List mcNodesHex = []
	cmd.multiChannelNodeIds?.each {
		mcNodes.add("${it.nodeId}:${it.endPointId}")
		String nodeHex = hubitat.helper.HexUtils.integerToHexString(it.nodeId, 1).toUpperCase()
		String epHex = hubitat.helper.HexUtils.integerToHexString(it.endPointId, 1).toUpperCase()
		mcNodesHex.add("${nodeHex}:${epHex}")
	}

	String dnis = nodesHex.join(", ")
	String mcDnis = mcNodesHex.join(", ")

	logDebug "Group ${grp} Association: ${nodesHex} || MC: ${mcNodesHex}"
}

void zwaveEvent(hubitat.zwave.commands.basicv1.BasicReport cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"
	flashStop() //Stop flashing if its running
	sendSwitchEvents(cmd.value, "physical", ep)
}

void zwaveEvent(hubitat.zwave.commands.switchmultilevelv2.SwitchMultilevelReport cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"

	String type = 'physical'
	if (now() < (state.lastDigital ?: 0) + 3000) {
		type = state.isDigital
		state.remove('isDigital')
	}
	if (type == 'physical') flashStop()

	sendSwitchEvents(cmd.value, type, ep)
}

void zwaveEvent(hubitat.zwave.commands.centralscenev3.CentralSceneNotification cmd, ep = 0) {
	logTrace "${cmd} (ep ${ep})"

	//Flip the sceneNumber if needed (per parameter setting)
	if (settings.sceneReverse) {
		if (cmd.sceneNumber == 1) cmd.sceneNumber = 2
		else if (cmd.sceneNumber == 2) cmd.sceneNumber = 1
		logTrace "Scene Reversed: ${cmd}"
	}

	Integer btnMultiplier = 2
	Map sceneEvt = [name: "", value: cmd.sceneNumber, desc: "", type: "physical", isStateChange: true]
	String actionType = ''
	String btnVal = ''

	switch (cmd.sceneNumber) {
		case 1:
			actionType = "up"
			break
		case 2:
			actionType = "down"
			break
		case 3:
			//Bump this to buttons 11-15
			actionType = "3way"
			sceneEvt.value = 11
			btnMultiplier = 1
			break
		default:
			logDebug "Unknown sceneNumber: ${cmd}"
	}

	//DoubleTapped
	if (actionType && cmd.keyAttributes == 3) {
		sceneEvt.name = "doubleTapped"
		sceneEvt.desc = "button ${sceneEvt.value} ${sceneEvt.name} [${actionType}]"
		sendEventLog(sceneEvt, ep)
	}

	switch (cmd.keyAttributes) {
		case 0:
			sceneEvt.name = "pushed"
			btnVal = "${actionType} 1x"
			break
		case 1:
			sceneEvt.name = "released"
			btnVal = "${actionType} released"
			break
		case 2:
			sceneEvt.name = "held"
			btnVal = "${actionType} held"
			break
		case { it >= 3 && it <= 6 }:
			sceneEvt.name = "pushed"
			sceneEvt.value = sceneEvt.value + (btnMultiplier * (cmd.keyAttributes - 2))
			btnVal = "${actionType} ${cmd.keyAttributes - 1}x"
			break
		default:
			logDebug "Unknown keyAttributes: ${cmd}"
	}

	if (actionType && btnVal) {
		sceneEvt.desc = "button ${sceneEvt.value} ${sceneEvt.name} [${btnVal}]"
		sendEventLog(sceneEvt, ep)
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

void sendSwitchEvents(rawVal, String type, Integer ep = 0) {
	String value = (rawVal ? "on" : "off")
	String desc = "switch is turned ${value}" + (type ? " (${type})" : "")
	sendEventLog(name: "switch", value: value, type: type, desc: desc, ep)
	turningOn[device.id] = 0

	if (rawVal || levelOff) {
		Integer level = (rawVal == 99 ? 100 : rawVal)
		if (level) level = convertLevel(level, false)

		desc = "level is set to ${level}%"
		if (type) desc += " (${type})"
		if (levelCorrection) desc += " [actual: ${rawVal}]"
		sendEventLog(name: "level", value: level, type: type, unit: "%", desc: desc, ep)
	}
}

void sendBasicButtonEvent(buttonId, String name) {
	String desc = "button ${buttonId} ${name} (digital)"
	sendEventLog(name: name, value: buttonId, type: "digital", desc: desc, isStateChange: true)
}


/*******************************************************************
 ***** Execute / Build Commands
 *******************************************************************/
void executeConfigureCmds() {
	logDebug "executeConfigureCmds..."
	List<String> cmds = []

	if (!firmwareVersion || !state.deviceModel) {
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

	state.resyncAll = false

	if (cmds) sendCommands(cmds)
}

void executeRefreshCmds() {
	List<String> cmds = []

	if (state.resyncAll || !firmwareVersion || !state.deviceModel) {
		cmds << mfgSpecificGetCmd()
		cmds << versionGetCmd()
		runIn(3, 'checkSceneReverse')
	}

	cmds << switchMultilevelGetCmd()

	state.lastDigital = now()
	state.isDigital = 'refresh'
	sendCommands(cmds)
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

		//Need to remove first then add in case we are at limit
		List oldNodeIds = state.assocNodes?."$i"?.findAll { !(it in settingNodeIds) }
		if (oldNodeIds) {
			if (logging) logDebug "Removing Group $i Association: ${convertIntListToHexList(oldNodeIds)} // $oldNodeIds"
			cmdsEach << associationRemoveCmd(i, oldNodeIds)
		}

		List newNodeIds = settingNodeIds.findAll { !(it in state.assocNodes?."$i") }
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

String getOnOffCmds(val, Integer endPoint = 0) {
	return getSetLevelCmds(val ? 0xFF : 0x00, null, endPoint)
}

String getSetLevelCmds(level, duration = null, Integer endPoint = 0) {
	Short modelSeries = Math.floor(safeToInt(state.deviceModel?.drop(3)) / 10)
	Short levelVal = safeToInt(level, 99)
	duration = (duration as Integer)

	// level 0xFF tells device to use last level, 0x00 is off
	if (levelVal != 0xFF && levelVal != 0x00) {
		//Convert level in range of min/max
		levelVal = convertLevel(levelVal, true)
		levelVal = validateRange(levelVal, 99, 1, 99)
	}

	// Duration Encoding:
	// 0x01..0x7F 1 second (0x01) to 127 seconds (0x7F) in 1 second resolution.
	// 0x80..0xFE 1 minute (0x80) to 127 minutes (0xFE) in 1 minute resolution.
	// 0xFF Factory default duration.

	//Convert seconds to minutes for 7x only
	if (duration > 120 && modelSeries == 7) {
		logDebug "getSetLevelCmds converting ${duration}s to ${Math.round(duration / 60)}min"
		duration = (duration / 60) + 127
	}

	Short durationVal = validateRange(duration, -1, -1, 254)
	if (duration == null || durationVal == -1) {
		// For model 2x switches the 0xFF default is 0 seconds, lets override it.
		if (modelSeries == 2) {
			durationVal = getParamValue("rampRate")
		} else {
			durationVal = 0xFF
		}
	}

	state.lastDigital = now()
	state.isDigital = 'digital'
	logDebug "getSetLevelCmds output [level:${levelVal}, duration:${durationVal}, endPoint:${endPoint}]"
	return switchMultilevelSetCmd(levelVal, durationVal, endPoint)
}


/*******************************************************************
 ***** Required for Library
 *******************************************************************/
//These have to be added in after the fact or groovy complains
void fixParamsMap() {
	paramDefinitions.ledColor.options << ledColorOptions
	paramDefinitions.autoOffInterval.options << autoOnOffIntervalOptions
	paramDefinitions.autoOnInterval.options << autoOnOffIntervalOptions
	paramDefinitions.rampRate.options << rampRateOptions
	paramDefinitions.rampRateOn.options << rampRateOptions
	paramDefinitions.rampRateOff.options << rampRateOptions
	paramDefinitions.holdRampRate.options << rampRateOptions
	paramDefinitions.zwaveRampRateOn.options << rampRateOptions
	paramDefinitions.zwaveRampRateOff.options << rampRateOptions
	paramDefinitions.remoteZWaveDim.options << rampRateOptions
	paramDefinitions.minimumBrightness.options << brightnessOptions
	paramDefinitions.maximumBrightness.options << brightnessOptions
	paramDefinitions.customBrightness.options << brightnessOptions
	paramDefinitions.basicCustomBrightness.options << brightnessOptions
	paramDefinitions.nightLight.options << brightnessOptions
	paramDefinitions.settings = [fixed: true]
}

Integer getParamValueAdj(Map param) {
	Integer paramVal = getParamValue(param)

	//Below is not needed for ZEN7X models
	if (state.deviceModel ==~ /ZEN7\d/) return paramVal

	switch (param.name) {
		case "autoOffEnabled":
			paramVal = getParamValue("autoOffInterval") == 0 ? 0 : 1
			break
		case "autoOffInterval":
			paramVal = paramVal ?: 60
			break
		case "autoOnEnabled":
			paramVal = getParamValue("autoOnInterval") == 0 ? 0 : 1
			break
		case "autoOnInterval":
			paramVal = paramVal ?: 60
			break
	}

	return paramVal
}


/*******************************************************************
 ***** Child/Other Functions
 *******************************************************************/
/*** Other Functions ***/
Boolean hardwareLevelCorrection() {
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion

	if ((devModel == "ZEN77") && ((firmware >= 2.10 && firmware < 10.0) || firmware >= 10.20)) {
		if (levelCorrection) { device.removeSetting("levelCorrection") }
		return true
	}
	return false
}

void checkSceneReverse() {
	String devModel = state.deviceModel
	BigDecimal firmware = firmwareVersion

	//Set the sceneReverse setting for known cases otherwise leave alone
	if ((devModel == "ZEN27" && firmware == 3.01) ||
		(devModel == "ZEN22" && firmware == 4.01) ||
		(devModel ==~ /ZEN7\d/)) {
		logDebug "Scene Reverse switched off, known Model/Firmware match found."
		device.updateSetting("sceneReverse", [value: false, type: "bool"])
	} else if ((devModel ==~ /ZEN2\d/)) {
		logDebug "Scene Reverse switched on, known Model/Firmware match found."
		device.updateSetting("sceneReverse", [value: true, type: "bool"])
	} else {
		logWarn "Scene Reverse unchanged, no known Model/Firmware match."
	}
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
import groovy.transform.Field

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
	device.updateSetting("logLevel", [value: level.toString(), type: "enum"])
	device.updateSetting("logLevelTime", [value: time.toString(), type: "enum"])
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
