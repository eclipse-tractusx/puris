# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
## v6.4.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**

## Added


### Changed
- Removed all files and references connected to ERP Adapter ([#1209](https://github.com/eclipse-tractusx/puris/pull/1209))


### Fixes
- Fix different locale and date time format across the application and make it en-GB everywhere ([#1287](https://github.com/eclipse-tractusx/puris/pull/1287))


### Version Bumps

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Limitations to anonymized submodels

Currently, the anonymized submodels are limited to single customer scenarios, where each Digital Twin is exclusive to one partner.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

- User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
- Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
- As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
- ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
- unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
- current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
- in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
- no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

- Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

- No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

- Add filters for transparency (bpnl, state)

## v6.3.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**

### Added

- Added IRS Adapter View
  - Added Irs jobs controller for getting all jobs and unit tests for the same ([#1250](https://github.com/eclipse-tractusx/puris/pull/1250))
  - Added controller for irs queue requests ([#1251](https://github.com/eclipse-tractusx/puris/pull/1251))
  - Added controller for irs root and partner grants ([#1252](https://github.com/eclipse-tractusx/puris/pull/1252))
  - Added new sidebar item "IRS Integration" with four data tables for root grants, partner grants, jobs and requests ([#1261](https://github.com/eclipse-tractusx/puris/pull/1261))
  - Added actions inside of the "IRS Integration" for adding new jobs and retrying failed requests ([#1266](https://github.com/eclipse-tractusx/puris/pull/1266))
  - Added documentation for configuring and using IRS adapter ([#1273](https://github.com/eclipse-tractusx/puris/pull/1273))
- Added initial DigitalTwinEventAPI Implementation
  - Added EDC asset and endpoint for DigitalTwinEventAPI ([#1260](https://github.com/eclipse-tractusx/puris/pull/1260))
  - Added logic for connect to child notifications ([#1267](https://github.com/eclipse-tractusx/puris/pull/1267))
  - Added SingleLevelUsageAsPlanned SAMM and asset implementation ([#1268](https://github.com/eclipse-tractusx/puris/pull/1268))
  - Added bruno tests and unit test for Connect to Child feature ([#1270](https://github.com/eclipse-tractusx/puris/pull/1270))
  - Added bruno tests for SingleLevelUsageAsPlanned ([#1274](https://github.com/eclipse-tractusx/puris/pull/1274))
  - Added Automatic IRS Contract Offering ([#1279](https://github.com/eclipse-tractusx/puris/pull/1279))

### Changed

- Update running of bruno collection tests ([#1219](https://github.com/eclipse-tractusx/puris/pull/1219))
- Removed DashboardView and StockView because they are not used anymore ([#1217](https://github.com/eclipse-tractusx/puris/pull/1217))
- Update misleading global asset id in materials table and add EDC URL do partners table and global asset ID to MPR table ([#1248](https://github.com/eclipse-tractusx/puris/pull/1248))
- Updated aggregated data handling to replace previous results for the same source disruption ([#1280](https://github.com/eclipse-tractusx/puris/pull/1280)).
- Removed unused local mock-util-service (iam-mock); local setup uses ssi-dim-wallet-stub only. ([#1283](https://github.com/eclipse-tractusx/puris/pull/1283))
- Fix digest for frontend and backend dockerfile to latest available including fix for CVE-2026-114938 ([#1308](https://github.com/eclipse-tractusx/puris/pull/1308))
- Updated backend dependencies to fix security vulnerabilities: Spring Boot 3.5.16, Keycloak 26.7.0, Keycloak policy enforcer 26.0.13, Jackson 2.21.9, Tomcat 10.1.62, Frontend image now upgrades Alpine packages during the build to pick up security fixes (libxml2) ([#1328](https://github.com/eclipse-tractusx/puris/pull/1328))

### Fixes

- Fix and allow multiple valid contracts to exist for an asset negotiation ([#1247](https://github.com/eclipse-tractusx/puris/pull/1247))
- Allow creating Root Data Exchange Request for notification with forwarded requests ([#1249](https://github.com/eclipse-tractusx/puris/pull/1249))
- Fix grant sync failing when second approval with the same notification reference arrives ([#1271](https://github.com/eclipse-tractusx/puris/pull/1271))
- Fix multiple customers now use the same partner material number instead of registering duplicates ([#1272](https://github.com/eclipse-tractusx/puris/pull/1272))


### Version Bumps

- bump org.bouncycastle:bcprov-jdk18on from 1.84 to 1.85
- bump org.bouncycastle:bcpkix-jdk18on from 1.74 to 1.85
- bump org.bouncycastle:bcutil-jdk18on from 1.74 to 1.85
- bump frontend ngins from 1.31.7 to 1.31.9 due to migration of namespace addressing CVE-2026-123007 ([#1308](https://github.com/eclipse-tractusx/puris/pull/1308))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Limitations to anonymized submodels

Currently, the anonymized submodels are limited to single customer scenarios, where each Digital Twin is exclusive to one partner.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

- User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
- Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
- As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
- ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
- unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
- current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
- in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
- no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

- Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

- No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

- Add filters for transparency (bpnl, state)

## v6.2.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Added IC Notification Message Header integration ([#1143](https://github.com/eclipse-tractusx/puris/pull/1143))
- Added logic for exchanging Data Exchange Requests and Approvals
  - Added backend implementation for data exchange request ([#1116](https://github.com/eclipse-tractusx/puris/pull/1116))
  - Added Data exchange request edc integration ([#1126](https://github.com/eclipse-tractusx/puris/pull/1126))
  - Added Data exchange approval edc integration ([#1173](https://github.com/eclipse-tractusx/puris/pull/1173))
  - Added frontend implementation of data exhcange requests and approvals ([#1175](https://github.com/eclipse-tractusx/puris/pull/1175))
  - Updated documentation files with new feature information ([#1190](https://github.com/eclipse-tractusx/puris/pull/1190))
  - Updated backend implementation with forwarding and tests ([#1198](https://github.com/eclipse-tractusx/puris/pull/1198))
  - Added frontend implementation of data exchange forwarding ([#1205](https://github.com/eclipse-tractusx/puris/pull/1205))
- Implement support for PartTypeInformation 2.0.0 submodel ([#1199](https://github.com/eclipse-tractusx/puris/pull/1199))
- Added IRS Adapter to exchange data with an external Item Relationship Service
  - Added PolicyStoreService and IrsRequestQueue to register policies on startup ([#1195](https://github.com/eclipse-tractusx/puris/pull/1195), [#1208](https://github.com/eclipse-tractusx/puris/pull/1208))
  - Added Logic to manage Irs Grants and keep them in sync with application state ([#1203](https://github.com/eclipse-tractusx/puris/pull/1203))
  - Added Job Management logic to create jobs and automatically poll for results ([#1205](https://github.com/eclipse-tractusx/puris/pull/1205))
- Add logic to handle aggregated supply chain data
  - Added base entities and repositories for Aggregated Supply Chain Data ([#1182](https://github.com/eclipse-tractusx/puris/pull/1182), [#1187](https://github.com/eclipse-tractusx/puris/pull/1187))
  - Added service and controller for Aggregated Supply Chain Data ([#1183](https://github.com/eclipse-tractusx/puris/pull/1183))
  - Added logic to map and save received irs job data ([#1184](https://github.com/eclipse-tractusx/puris/pull/1184))
  - Added frontend for Aggregated Supply Chain Data ([#1201](https://github.com/eclipse-tractusx/puris/pull/1201))
- Added link to affected outgoing material on the material details header, showing open demand/capacity notifications affecting a material via its descendant (child) materials ([#1202](https://github.com/eclipse-tractusx/puris/pull/1202))
- Added logic to create missing partner contract definitions and policies during migrations ([#1225](https://github.com/eclipse-tractusx/puris/pull/1225))

### Changed

- Refactor usage of direction-characteristics ([#1128](https://github.com/eclipse-tractusx/puris/pull/1128))
- Remove demonstrator data injection via command line runner ([#1132](https://github.com/eclipse-tractusx/puris/pull/1132))
- Updated table row height and selection behavior ([#1135](https://github.com/eclipse-tractusx/puris/pull/1135))

### Fixes

- Fixed master data material relations showing always the same, most recent entry in the table ([#1235](https://github.com/eclipse-tractusx/puris/pull/1235))
- Fix the new part type information controller that was causing an issue with the DTR tests ([#1204](https://github.com/eclipse-tractusx/puris/pull/1204))
- Create self-contracts for all supported profile versions, and extend self-contracting to the anonymized submodels and PartTypeInformation ([#1216](https://github.com/eclipse-tractusx/puris/pull/1216))
- improved check for existing policies ([#1220](https://github.com/eclipse-tractusx/puris/pull/1220), [#1221](https://github.com/eclipse-tractusx/puris/pull/1221))
- allow requests with own bpnl in part type controller for irs ([#1222](https://github.com/eclipse-tractusx/puris/pull/1222))
- Fixed validity dates and renamed allowedBpnls property to allowedBpnlSet for Chain Opening Grants ([#1224](https://github.com/eclipse-tractusx/puris/pull/1224))
- Renamed "validUntil" to "validTo" in chain opening grants ([#1226](https://github.com/eclipse-tractusx/puris/pull/1226))
- Updated AggregatedMaterialDataNode and its children to allow for proper mapping of job data ([#1227](https://github.com/eclipse-tractusx/puris/pull/1227))
- Ignore parent object when converting aggregated data nodes to json ([#1228](https://github.com/eclipse-tractusx/puris/pull/1228))
- Handle partial IRS job failures gracefully ([#1234](https://github.com/eclipse-tractusx/puris/pull/1234))
- Chart lint and test workflow can now push images to the local kind registry (Buildx configured for plain HTTP) ([#1325](https://github.com/eclipse-tractusx/puris/pull/1325))

### Version Bumps

- update frontend dependencies ([#1212](https://github.com/eclipse-tractusx/puris/pull/1212))
  - bump browserslist from 4.28.1 to 4.28.9
  - bump caniuse-lite from 1.0.30001777 to 1.0.30001810
  - bump electron-to-chromium from 1.5.307 to 1.5.423
  - bump js-yaml from 4.2.0 to 4.3.2
  - bump brace-expansion from 1.1.15 to 1.1.18 and from 2.1.1 to 2.1.4
  - bump nanoid from 3.3.12 to 3.3.18
  - bump node-releases from 2.0.36 to 2.0.54
  - bump postcss from 8.5.15 to 8.5.28
  - bump update-browserslist-db from 1.2.3 to 1.3.2
  - bump websocket-driver from 0.7.4 to 0.7.5
  - bump baseline-browser-mapping from 2.10.0 to 2.11.21
  - remove unused yaml@2.9.0
- bump `org.postgresql:postgresql` from `42.7.11` to `42.7.12` ([#1213](https://github.com/eclipse-tractusx/puris/pull/1213))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Limitations to anonymized submodels

Currently, the anonymized submodels are limited to single customer scenarios, where each Digital Twin is exclusive to one partner.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

- User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
- Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
- As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
- ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
- unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
- current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
- in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
- no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

- Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

- No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

- Add filters for transparency (bpnl, state)

## v6.1.1

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- /

### Fixes

- **replaced `BCryptPasswordEncoder` with a custom HMAC-SHA256-based `AnonymizationService` for hashing identifiers in anonymized submodels** ([#1180](https://github.com/eclipse-tractusx/puris/pull/1180))

### Version Bumps

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Limitations to anonymized submodels

 Currently, the anonymized submodels are limited to single customer scenarios, where each Digital Twin is exclusive to one partner. 
#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v6.1.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- **restricted anonymized submodels (`DeliveryInformationAnonymized`, `PlannedProductionOutputAnonymized`, `ItemStockAnonymized`) to be consumable only via the provider's own EDC** ([#1174](https://github.com/eclipse-tractusx/puris/pull/1174))
  - the partner's BPNL is now part of the submodel `href` as a path segment, used to identify which partner's data to serve
  - the Controller now validates the `edc-bpn` header against the provider's own BPNL and rejects mismatches with `403 Forbidden`
  - added a migration task that automatically updates existing Digital Twins with the new `href` format on next application start
  - updated Bruno anonymized-submodel-exchange tests to negotiate and pull via the supplier's own EDC

### Fixes

- /

### Version Bumps

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Limitations to anonymized submodels

 Currently, the anonymized submodels are limited to single customer scenarios, where each Digital Twin is exclusive to one partner. 
#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v6.0.1

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- /

### Fixes

- /

### Version Bumps

- security vulnerability fixes for frontend dependencies ([#1161](https://github.com/eclipse-tractusx/puris/pull/1161))
  - bump postcss from 8.5.8 to 8.5.15
  - bump vite from 7.3.1 to 8.0.16
  - bump flatted from 3.2.9 to 3.4.2
  - bump react-router from 6.30.3 to 7.16.0
  - remove picomatch
- security vulnerability fixes for backend dependencies ([#1159](https://github.com/eclipse-tractusx/puris/pull/1159))
  - bump org.bouncycastle:bcprov-jdk18on from 1.78 to 1.84
  - bump org.postgresql:postgresql from 42.7.3 to 42.7.11

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v6.0.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Added environment variable for default production time ([#1072](https://github.com/eclipse-tractusx/puris/pull/1072))
- Added anonymized data exchnge in upstream direction ([#1149](https://github.com/eclipse-tractusx/puris/pull/1149))
  - Added submodel implementation for delivery information anonymized ([#1095](https://github.com/eclipse-tractusx/puris/pull/1095))
  - Added submodel implementation for item stock anonymized ([#1096](https://github.com/eclipse-tractusx/puris/pull/1096))
  - Added submodel implementation for planned production output anonymized ([#1099](https://github.com/eclipse-tractusx/puris/pull/1099))
  - Added bruno tests for delivery information anonymized ([#1101](https://github.com/eclipse-tractusx/puris/pull/1101))
  - Added bruno tests for anonymized submodel data exchange ([#1130](https://github.com/eclipse-tractusx/puris/pull/1130))
  - Added documentation for anonymized data exchange ([#1146](https://github.com/eclipse-tractusx/puris/pull/1146))
  - Added draft semantic models for anonymized data models ([#1089](https://github.com/eclipse-tractusx/puris/pull/1098))
  - Added Migration runner to automatically update digital twins with new submodels ([#1147](https://github.com/eclipse-tractusx/puris/pull/1147))
- Added SingleLevelBomAsPlanned implementation ([#1152](https://github.com/eclipse-tractusx/puris/pull/1152))
  - Added backend implementation for material relations ([#1097](https://github.com/eclipse-tractusx/puris/pull/1097))
  - Added EDC offering for SingleLevelBomAsPlanned ([#1102](https://github.com/eclipse-tractusx/puris/pull/1102))
  - Added unit tests for SingleLevelBomAsPlanned ([#1121](https://github.com/eclipse-tractusx/puris/pull/1121))
  - Added frontend implementation for material relations ([#1113](https://github.com/eclipse-tractusx/puris/pull/1113))
  - Added Bruno tests for SingleLevelBomAsPlanned ([#1124](https://github.com/eclipse-tractusx/puris/pull/1124))

### Changed

- changed chart repository for postgres to cloudpirates ([#1148](https://github.com/eclipse-tractusx/puris/pull/1148))
- implement [`v4alpha/connectordiscovery/dspaceversionparams`](https://eclipse-tractusx.github.io/api-hub/tractusx-edc/0.11.2/control-plane/swagger-ui/#/) for CX-0018 compliance ([#1068](https://github.com/eclipse-tractusx/puris/pull/1068))
- switched from upstream edc titanium library to vanilla titanium library ([#1068](https://github.com/eclipse-tractusx/puris/pull/1068))
- upgraded to EDC version 0.12.0 and DTR version 0.11.0 ([#1125](https://github.com/eclipse-tractusx/puris/pull/1125))
- migrated to policy profile 2509 and adapted support for DSP 1.0 ([#1125](https://github.com/eclipse-tractusx/puris/pull/1125))
- implemented edc cross version communication support ([#1136](https://github.com/eclipse-tractusx/puris/pull/1136))
- refactored EDC integration with better separation of concerns ([#1144](https://github.com/eclipse-tractusx/puris/pull/1144))
- updated negotiation and transfer logic to utilize latest DSP version ([#1153](https://github.com/eclipse-tractusx/puris/pull/1153))
- Fixed frontend Catalog to handle both versions recieved by the backend ([#1157](https://github.com/eclipse-tractusx/puris/pull/1157))

### Fixes

- /

### Version Bumps

- upgraded Postgresql to version 18 ([#1148](https://github.com/eclipse-tractusx/puris/pull/1148))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v5.1.1

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- /

### Fixes

- deletes present data before creating new rows with rollback functionality([#1120](https://github.com/eclipse-tractusx/puris/pull/1120/))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v5.1.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Feature: Added update logic for operational information ([#1069](https://github.com/eclipse-tractusx/puris/pull/1069/)):
  - added update logic for Stock Modal ([#1022](https://github.com/eclipse-tractusx/puris/pull/1022/))
  - added update logic for delivery information ([#1004](https://github.com/eclipse-tractusx/puris/pull/1004))
  - added update logic for demand Modal ([#1028](https://github.com/eclipse-tractusx/puris/pull/1028))
  - added update logic for production information ([#1037](https://github.com/eclipse-tractusx/puris/pull/1037))
  - updated user guide ([#1070](https://github.com/eclipse-tractusx/puris/pull/1070))
- Added component to copy text to clipboard for puris frontend ([#1058](https://github.com/eclipse-tractusx/puris/pull/1058))
- Added version to about license ([#1067](https://github.com/eclipse-tractusx/puris/pull/1067))
- Added update flow to Material Details View buttons ([#1034](https://github.com/eclipse-tractusx/puris/pull/1034))
- Add Update Partner Data Batch
  - Prepare backend for batch ([#1105](https://github.com/eclipse-tractusx/puris/pull/1105))
  - Incorporate scheduling service, controllers and test ([#1106](https://github.com/eclipse-tractusx/puris/pull/1106))
  - Implement frontend, cleanup scheduler and documentation ([#1107](https://github.com/eclipse-tractusx/puris/pull/1107))
  - Add missing frontend endpoint path in chart ([#1112](https://github.com/eclipse-tractusx/puris/pull/1112))
  - Fix typo in frontend endpoint path (in chart) ([#1114](https://github.com/eclipse-tractusx/puris/pull/1114))

### Changed

- switch to ssi-dim-wallet-stub instead of own mock-util-service (now DCP 1.0 is used) ([#1066](https://github.com/eclipse-tractusx/puris/pull/1066))
- parametrize business partner identifiers in local deployment ([#1073](https://github.com/eclipse-tractusx/puris/pull/1073))
- Bump frontend dependencies ([#1107](https://github.com/eclipse-tractusx/puris/pull/1107))
  - `rollup` from `4.28.0` to `4.59.0`
  - `@remix-run/route` from `1.14.2` to `1.32.2`
  - `minimatch` (eslint) from `3.1.2` to `3.15`
  - `minimatch` (eslint-plugin) from `9.0.5` to `9.0.9`

### Fixes

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v5.0.1

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- /

### Fixes

- don't fail during startup if own partner already exists ([#1062](https://github.com/eclipse-tractusx/puris/pull/1062))
- in demo setup, skip setup if run has been performed before ([#1065](https://github.com/eclipse-tractusx/puris/pull/1065))
- Improved documentation, added option for persitent containers and a .env file for bruno ([1024](https://github.com/eclipse-tractusx/puris/pull/1024))
- fixed incorrect expected heading in E2E test suite ([#1057](https://github.com/eclipse-tractusx/puris/pull/1057))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v5.0.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- added Master data page for viewing all materials and option to add material as an admin ([#1044](https://github.com/eclipse-tractusx/puris/pull/1044))
- added Partner table and creation modal to Master data page ([#1054](https://github.com/eclipse-tractusx/puris/pull/1054))
- added Material-Partner Relation table and creation modal to master data page ([#1059](https://github.com/eclipse-tractusx/puris/pull/1059))

### Changed

- /

### Fixes

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v4.1.1

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- added detailed error messages for formulas in excel imports ([#1036](https://github.com/eclipse-tractusx/puris/pull/1036))

### Changed

- bump spring boot from 3.5.4 to 3.5.7 ([#1040](https://github.com/eclipse-tractusx/puris/pull/1040))
- ci(quality-checks.yaml): configure notice file checks ([#1041](https://github.com/eclipse-tractusx/puris/pull/1041))
- bump dtr version to 0.10.0-RC1 ([#1043](https://github.com/eclipse-tractusx/puris/pull/1043))
- bump edc version to 0.10.2 ([#1043](https://github.com/eclipse-tractusx/puris/pull/1043))

### Fixes

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v4.1.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Added improved error messages for refresh materials ([#995](https://github.com/eclipse-tractusx/puris/pull/995))
- Added Material Number in material details view ([#1005](https://github.com/eclipse-tractusx/puris/pull/1005))
- added formula support for excel imports ([#1020](https://github.com/eclipse-tractusx/puris/pull/1020))

### Changed

- Refactored partner service to use patternStore regexes for BPNL/S/A ([#1001](https://github.com/eclipse-tractusx/puris/pull/1001))

### Fixes

- /

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v4.0.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- /

### Changed

- /

### Fixes

- Fixed invalid framework policy in the bruno DTR setup ([#967](https://github.com/eclipse-tractusx/puris/pull/967))
- Fixed Modal dialogs not updating when deleting entries for materials ([#984](https://github.com/eclipse-tractusx/puris/pull/984))
- Allow 0 values in all reported and most own data to improve application resiliency ([#991](https://github.com/eclipse-tractusx/puris/pull/991))
- Fixed product and material stocks always including values for all materials ([#994](https://github.com/eclipse-tractusx/puris/pull/994))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v3.4.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Added possibility to suppress asset and contract creation for DTR if already covered by another application ([#963](https://github.com/eclipse-tractusx/puris/pull/963))

### Changed

- /

### Fixes

* Fixed import bugs for empty rows and duplicate stocks ([#961](https://github.com/eclipse-tractusx/puris/pull/961))

### Known Knowns

#### Running With Shared DTR and EDC

PURIS FOSS may not be run on a shared DTR and EDC with full scope. See [Admin Guide](docs/admin/Admin_Guide.md#running-the-puris-foss-application-on-shared-enablement-services) for more information of possible scenarios.

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v3.3.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Added unit tests Excel imports ([#922](https://github.com/eclipse-tractusx/puris/pull/922))
* Added role based permission handling for endpoints ([#925](https://github.com/eclipse-tractusx/puris/pull/925))
* Added Excel import page with template files download ([#930](https://github.com/eclipse-tractusx/puris/pull/930))

### Changed

* Updated End-to-End tests to support local authentication ([#920](https://github.com/eclipse-tractusx/puris/pull/920))
* Update DemandAndCapacityNotification API to implement standard version 2.0 ([#921](https://github.com/eclipse-tractusx/puris/pull/921))
* Update Frontend Notification View with grouping based on disruptionId and seperating by status, forwarding connected notifications, editing and resolving notifications ([#926](https://github.com/eclipse-tractusx/puris/pull/926))
* CI: Trivy workflow should not fail if critical or high vulnerabilities are found ([#948](https://github.com/eclipse-tractusx/puris/pull/948)).

### Fixes

* Drop further security capabilities and apply default seccomp in chart's deployments ([#938](https://github.com/eclipse-tractusx/puris/pull/938))
* Fixed notification resolution validation issue ([#952](https://github.com/eclipse-tractusx/puris/pull/952))
* Fixed notification resolution start date validation ([#954](https://github.com/eclipse-tractusx/puris/pull/954))
* Fixed E2E test for sidebar ([#958](https://github.com/eclipse-tractusx/puris/pull/958))

### Chore

* Updated open API ([#929](https://github.com/eclipse-tractusx/puris/pull/929))
* Updated dependencies to resolve high and critical security vulnerabilities ([#932](https://github.com/eclipse-tractusx/puris/pull/932))
* Updated User guide with the updated notification view and the new import page ([#933](https://github.com/eclipse-tractusx/puris/pull/933))
* Updated Arc42 documentation ([#937](https://github.com/eclipse-tractusx/puris/pull/937))
* Bump helm test workfow to new kubernetes version and latest q-gates puris version ([#938](https://github.com/eclipse-tractusx/puris/pull/938))

### Version Bumps

* Digital Twin Registry to 0.9.0-RC1 ([#957](https://github.com/eclipse-tractusx/puris/pull/957))

### Known Knowns

#### Upgradeability

Data base migrations are performed but assets.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract negotiations, responsibility lies with Company Admin role  
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR, one for all submodels), negotiation happens automatically based on this  
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)  
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail  
  --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented  
  --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations  
  --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level  
  --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place  
  --> enhance visualization or specific Error message to user
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

##### Overall

* Brief description at the top of each page describing content would be nice for better user experience.

##### Catalog

* No action possible -> unclear to user when and how user will consume an offer

##### Negotiations

* Add filters for transparency (bpnl, state)

## v3.2.0

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Implement Excel imports through
  API ([#897](https://github.com/eclipse-tractusx/puris/pull/897/), [#907](https://github.com/eclipse-tractusx/puris/pull/907))
* Added liquibase for database migrations ([#913](https://github.com/eclipse-tractusx/puris/pull/913))

### Changed

* Use the frontend's existing keycloak authentication to authorize backend calls ([#896](https://github.com/eclipse-tractusx/puris/pull/896)) (**moved IDP configuration and IDP no longer optional**)

### Fixes

* Added lastUpdatedOnDateTime to local representations of Demand, Production and Delivery ([#908](https://github.com/eclipse-tractusx/puris/pull/908))

## [v3.1.0](https://github.com/eclipse-tractusx/puris/releases/tag/3.1.0)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* One line local deployment script ([#469](https://github.com/eclipse-tractusx/puris/pull/469))
* End-to-end tests using Cypress ([#868](https://github.com/eclipse-tractusx/puris/pull/868))

### Changed

* Switch to spring actuator helm endpoint including enhancement of health, liveness and startup probe ([#469](https://github.com/eclipse-tractusx/puris/pull/469))
* Company name and BPNL display in the sidebar for easier distinguishing between applications ([#837](https://github.com/eclipse-tractusx/puris/pull/837))
* Updated partner data request flow to automatically update the UI when the data is received ([#847](https://github.com/eclipse-tractusx/puris/pull/847))
* Extended Days of Supply unit tests in the backend to include some additional edge cases ([#870](https://github.com/eclipse-tractusx/puris/pull/870))

Fixes

* Expect dtr base url to include `api/v3` in asset ([#824](https://github.com/eclipse-tractusx/puris/pull/824)) (**updated default values and asset definition**)
* Creating own partner entity does not run into ([#838](https://github.com/eclipse-tractusx/puris/pull/838))
* submodel endpoint returns 501 instead of 500 for operations not
  implemented ([#850](https://github.com/eclipse-tractusx/puris/pull/850))
* Creating own partner entity does not run into exception ([#838](https://github.com/eclipse-tractusx/puris/pull/838))
* Submodels are exposed via `submodel/$value` and not `$value` including the update of
  SubmodelDescriptors ([#849](https://github.com/eclipse-tractusx/puris/pull/849))
* use own bpnl as default tenant (`Edc-Bpn`) when updating own dtr and only use partner BPNL in
  externalSubjectId ([#849](https://github.com/eclipse-tractusx/puris/pull/849))
* use `assetId` instead of `semanticId` and `dct:type=submodel` during catalog request for submodel
  assets ([#849](https://github.com/eclipse-tractusx/puris/pull/849))
* use the correct request when refreshing material data from customers ([#879](https://github.com/eclipse-tractusx/puris/pull/879))
* add the correct role to the login commands in cypress tests and utilize sessions to optimize login logic ([#889](https://github.com/eclipse-tractusx/puris/pull/889))
* fix bruno integration test suite ([#893](https://github.com/eclipse-tractusx/puris/pull/893))

Chore

* Added missing notice sections for markdown files ([#884](https://github.com/eclipse-tractusx/puris/pull/884))
* Updated User Guide ([#883](https://github.com/eclipse-tractusx/puris/pull/883))
* Updated open API ([#894](https://github.com/eclipse-tractusx/puris/pull/894))

CI

* reduce dashtool failures during test and dependency check in backend ([#890](https://github.com/eclipse-tractusx/puris/pull/890))

Version Bumps

* Infrastructure Components
  * Tractus-X Connector to 0.10.0-rc2 ([#872](https://github.com/eclipse-tractusx/puris/pull/872))
  * Digital Twin Registry to 0.8.0-RC1 ([#872](https://github.com/eclipse-tractusx/puris/pull/872))
* Backend Dependencies
  * spring-boot from 3.4.3 to 3.4.5 in /backend ([#871](https://github.com/eclipse-tractusx/puris/pull/871))

### Removed

N.A.

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses a Keycloak integration.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place --> **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v3.0.0](https://github.com/eclipse-tractusx/puris/releases/tag/3.0.0)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Added banner for puris backend ([#556](https://github.com/eclipse-tractusx/puris/pull/556))
* Add bruno integration test collection ([#546](https://github.com/eclipse-tractusx/puris/pull/546))

### Changed

Fixes

* Encode material numbers in frontend parameters with base64 ([#512](https://github.com/eclipse-tractusx/puris/pull/512), [#580](https://github.com/eclipse-tractusx/puris/pull/580))(*breaking change*)
* Change log message for already existing edc assets on startup ([547](https://github.com/eclipse-tractusx/puris/pull/547))
* Don't return own partner entity from partner/all endpoint ([#563](https://github.com/eclipse-tractusx/puris/pull/563))
* Fix material number issues and partner/all endpoint in integration test suite ([#689](https://github.com/eclipse-tractusx/puris/pull/689))
* improve demand and capacity notification (accept material number correctly, added test, role specific differentiation) ([#576](https://github.com/eclipse-tractusx/puris/pull/576))
* Can't create select a partner when creating deliveries ([#800](https://github.com/eclipse-tractusx/puris/pull/800))
* Missing indicators for mandatory fields ([#800](https://github.com/eclipse-tractusx/puris/pull/800))
* Update "Supplier Site" label on add demand dialog to "Expected Supplier Site" ([#800](https://github.com/eclipse-tractusx/puris/pull/800))
* fixed translation of weekdays to english language ([#800](https://github.com/eclipse-tractusx/puris/pull/800))
* fixed missing mandatory indicator for Estimated Completion Time ([#801](https://github.com/eclipse-tractusx/puris/pull/801))

UI enhancements

* Reworked UI theme ([#709](https://github.com/eclipse-tractusx/puris/pull/709))
* Added Material List View ([#732](https://github.com/eclipse-tractusx/puris/pull/732))
* Added Material Details View ([#747](https://github.com/eclipse-tractusx/puris/pull/747), [#750](https://github.com/eclipse-tractusx/puris/pull/750))
* Integrated Stock View into Material Details View ([#778](https://github.com/eclipse-tractusx/puris/pull/778))

Days of Supply Information implementation

* Added Days of Supply EDC integration ([#694](https://github.com/eclipse-tractusx/puris/pull/694))
* Added Days of Supply to the frontend ([#776](https://github.com/eclipse-tractusx/puris/pull/776))
* Added unit tests for Days of Supply to the backend ([#454](https://github.com/eclipse-tractusx/puris/issues/454), [#694](https://github.com/eclipse-tractusx/puris/pull/694))
* Add integration test cases for bruno for days of supply ([#752](https://github.com/eclipse-tractusx/puris/pull/752))
* Fix days of supply calculation by only relying on the projected stocks without the addedValue ([#773](https://github.com/eclipse-tractusx/puris/pull/773))

CI

* Added workflow for backend unit tests ([#616](https://github.com/eclipse-tractusx/puris/pull/616))
* Added trufflehog secret scanning tool ([#531](https://github.com/eclipse-tractusx/puris/pull/531), [#555](https://github.com/eclipse-tractusx/puris/pull/555))
* Updated Triviy version and workflow failure ([#452](https://github.com/eclipse-tractusx/puris/pull/452))
* Changed Helm Test workflow to only check for version bump in the end so that version bumps are not enforced anymore ([#450](https://github.com/eclipse-tractusx/puris/pull/450))

Chore

* Changed license headers to follow TRG 7.02 ([#562](https://github.com/eclipse-tractusx/puris/pull/562))
* Cleaned up erp adapter request feature ([#578](https://github.com/eclipse-tractusx/puris/pull/578))
* Updated User Guide ([#780](https://github.com/eclipse-tractusx/puris/pull/780))
* Update of swagger documentation ([#794](https://github.com/eclipse-tractusx/puris/pull/794))

Version Bumps

* Infrastructure Components
    * Tractus-X Connector to 0.8.0 ([#705](https://github.com/eclipse-tractusx/puris/pull/705)) and 0.9.0-rc2 ([#781](https://github.com/eclipse-tractusx/puris/pull/781))
    * Digital Twin Registry to 0.7.0 ([#781](https://github.com/eclipse-tractusx/puris/pull/781))
* Backend Dependencies
    * edc-connector-version from 0.7.0 to 0.11.1 in /backend ([#781](https://github.com/eclipse-tractusx/puris/pull/781))
    * org.springdoc:springdoc-openapi-starter-webmvc-ui in /backend ([#790](https://github.com/eclipse-tractusx/puris/pull/790))
    * org.springframework.boot:spring-boot-starter-parent in /backend ([#790](https://github.com/eclipse-tractusx/puris/pull/790))
* IAM Mock (Local Deployment)
    * jinja2 from 3.1.4 to 3.1.5 ([#784](https://github.com/eclipse-tractusx/puris/pull/784))
    * python-multipart from 0.0.7 to 0.0.18 ([#784](https://github.com/eclipse-tractusx/puris/pull/784))
    * starlette from 0.37.2 to 0.40.0 ([#784](https://github.com/eclipse-tractusx/puris/pull/784))
    * cryptography from 42.0.5 to 44.0.1 ([#784](https://github.com/eclipse-tractusx/puris/pull/784))
* CI
    * peter-evans/dockerhub-description from 3.4.2 to 4.0.0 ([#460](https://github.com/eclipse-tractusx/puris/pull/460))
    * actions/checkout from 4.1.6 to 4.2.3 ([#461](https://github.com/eclipse-tractusx/puris/pull/461), [#629](https://github.com/eclipse-tractusx/puris/pull/629), [#607](https://github.com/eclipse-tractusx/puris/pull/607), [#646](https://github.com/eclipse-tractusx/puris/pull/646))
    * actions/setup-node from 4.0.2 to 4.1.0 ([#552](https://github.com/eclipse-tractusx/puris/pull/552), [#594](https://github.com/eclipse-tractusx/puris/pull/594), [#650](https://github.com/eclipse-tractusx/puris/pull/650))
    * trufflesecurity/trufflehog from 3.80.2 to 3.82.13 ([#544](https://github.com/eclipse-tractusx/puris/pull/544), [#557](https://github.com/eclipse-tractusx/puris/pull/557), [#571](https://github.com/eclipse-tractusx/puris/pull/571), [#588](https://github.com/eclipse-tractusx/puris/pull/588), [#603](https://github.com/eclipse-tractusx/puris/pull/603), [#608](https://github.com/eclipse-tractusx/puris/pull/608), [#610](https://github.com/eclipse-tractusx/puris/pull/610), [#630](https://github.com/eclipse-tractusx/puris/pull/630), [#636](https://github.com/eclipse-tractusx/puris/pull/636), [#639](https://github.com/eclipse-tractusx/puris/pull/639), [#651](https://github.com/eclipse-tractusx/puris/pull/651))
    * docker/setup-buildx-action from 3.3.0 to 3.7.1 ([#553](https://github.com/eclipse-tractusx/puris/pull/553), [#618](https://github.com/eclipse-tractusx/puris/pull/618))
    * docker/login-action from 3.1.0 to 3.3.0 ([#548](https://github.com/eclipse-tractusx/puris/pull/548))
    * docker/setup-qemu-action from 3.0.0 to 3.2.0 ([#549](https://github.com/eclipse-tractusx/puris/pull/549))
    * github/codeql-action from 3.25.10 to 3.26.13 ([#545](https://github.com/eclipse-tractusx/puris/pull/545), [#558](https://github.com/eclipse-tractusx/puris/pull/558), [#567](https://github.com/eclipse-tractusx/puris/pull/567), [#569](https://github.com/eclipse-tractusx/puris/pull/569), [#589](https://github.com/eclipse-tractusx/puris/pull/589), [#593](https://github.com/eclipse-tractusx/puris/pull/593), [#604](https://github.com/eclipse-tractusx/puris/pull/604), [#614](https://github.com/eclipse-tractusx/puris/pull/614), [#624](https://github.com/eclipse-tractusx/puris/pull/624), [#632](https://github.com/eclipse-tractusx/puris/pull/632), [#645](https://github.com/eclipse-tractusx/puris/pull/645))
    * actions/setup-java from 3.13.0 to 4.5.0 ([#535](https://github.com/eclipse-tractusx/puris/pull/535), [#605](https://github.com/eclipse-tractusx/puris/pull/605), [#628](https://github.com/eclipse-tractusx/puris/pull/628), [#649](https://github.com/eclipse-tractusx/puris/pull/649))
    * docker/build-push-action from 5.3.0 to 6.9.0 ([#543](https://github.com/eclipse-tractusx/puris/pull/543), [#612](https://github.com/eclipse-tractusx/puris/pull/612))
    * actions/setup-python from 5.1.1 to 5.2.0 ([#570](https://github.com/eclipse-tractusx/puris/pull/570)) to 5.3.0 ([#648](https://github.com/eclipse-tractusx/puris/pull/648))
    * checkmarx/kics-github-action from 2.1.0 to 2.1.3 ([#560](https://github.com/eclipse-tractusx/puris/pull/560), [#619](https://github.com/eclipse-tractusx/puris/pull/619))
    * aquasecurity/trivy-action from 0.22.0 to 0.24.0 ([#559](https://github.com/eclipse-tractusx/puris/pull/559),[#627](https://github.com/eclipse-tractusx/puris/pull/627), [#635](https://github.com/eclipse-tractusx/puris/pull/635))
    * keycloak-js from 23.0.5 to 25.0.6 in /frontend ([#595](https://github.com/eclipse-tractusx/puris/pull/595))

### Removed

N.A.

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses a Keycloak integration.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (withoutv code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only has notnot implemented --> clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place --> **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v2.1.0](https://github.com/eclipse-tractusx/puris/releases/tag/2.1.0)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs
and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* **ERP Adapter**
  * Added client ([#443](https://github.com/eclipse-tractusx/puris/pull/443))
  * Added trigger service ([#474](https://github.com/eclipse-tractusx/puris/pull/474))
  * Added button to frontend ([#504](https://github.com/eclipse-tractusx/puris/pull/504))
* backend implementation for Days of Supply ([CX-0145](https://catenax-ev.github.io/docs/next/standards/CX-0145-DaysofsupplyExchange)) ([#441](https://github.com/eclipse-tractusx/puris/pull/441))
* Demand and Capacity Notifications ([CX-0146](https://catenax-ev.github.io/docs/next/standards/CX-0146-SupplyChainDisruptionNotifications)) can be sent between partners ([#447](https://github.com/eclipse-tractusx/puris/pull/447), [#451](https://github.com/eclipse-tractusx/puris/pull/451))

### Changed

Fixes

* Fail contract negotiation if non-empty obligations or prohibitions are set ([#509](https://github.com/eclipse-tractusx/puris/pull/509))
* Use expanded jsonLD when evaluating catalog offers ([#416](https://github.com/eclipse-tractusx/puris/pull/416))
* Publish cxId to DTR when retrieving Part Type later ([#483](https://github.com/eclipse-tractusx/puris/pull/483))

CI

* Trivy Workflow ([#452](https://github.com/eclipse-tractusx/puris/pull/452))
* Helm Test to only check for version bump in the end so that version bumps are not enforced anymore ([#450](https://github.com/eclipse-tractusx/puris/pull/450))

Chore

* Updated license information ([#468](https://github.com/eclipse-tractusx/puris/pull/468), [#476](https://github.com/eclipse-tractusx/puris/pull/476), [#527](https://github.com/eclipse-tractusx/puris/pull/527))
* Update of swagger documentation ([#514](https://github.com/eclipse-tractusx/puris/pull/514), [#516](https://github.com/eclipse-tractusx/puris/pull/516))
* Version Bumps
  * Infrastructure Components
    * Tractus-X EDC to 0.7.3 ([#508](https://github.com/eclipse-tractusx/puris/pull/508))
    * Digital Twin Registry to 0.5.0 ([#496](https://github.com/eclipse-tractusx/puris/pull/496))
  * Backend Dependencies
    * spring boot starter parent to 3.3.1 ([#471](https://github.com/eclipse-tractusx/puris/pull/471))
  * Frontend Dependencies
    * vite to 5.3.3 ([#481](https://github.com/eclipse-tractusx/puris/pull/481))
    * postcss to 8.4.39 ([#478](https://github.com/eclipse-tractusx/puris/pull/478))
    * braces to 3.0.3 ([#453](https://github.com/eclipse-tractusx/puris/pull/453))
    * typescript-eslint/eslint-plugin to 7.0.0 (7.0.0)
  * IAM Mock (Local Deployment): certify to 2024.7.4 ([#484](https://github.com/eclipse-tractusx/puris/pull/484))
  * CI
    * actions/setup-python to 5.1.1 ([#492](https://github.com/eclipse-tractusx/puris/pull/492))
    * github/codeql-action to 3.25.10 ([#448](https://github.com/eclipse-tractusx/puris/pull/448))
    * checkmarx/kics-github-action to 2.1.0 ([#446](https://github.com/eclipse-tractusx/puris/pull/446))
    * actions/download-artifact to 4.1.7 ([#396](https://github.com/eclipse-tractusx/puris/pull/396))
    * azure/setup-helm to 4 ([#395](https://github.com/eclipse-tractusx/puris/pull/395))

### Removed

N.A.

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses an API-KEY.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these
  rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (without
  code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with
  and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only not implemented -->
  clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have
  been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place -->
  **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.


Stocks

* user needs better guidance to click on a stock to update it (else error prone to enter one
  slightly different attribute and Add instead of update)
* Refresh -- update request has been sent successfully. -> more information regarding data transfer needed for user

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v2.0.2](https://github.com/eclipse-tractusx/puris/releases/tag/2.0.2)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs
and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Added backend implementation to CRUD Demand and Capacity
  Notifications ([#415](https://github.com/eclipse-tractusx/puris/pull/415))
* Added ERP response interface ([#418](https://github.com/eclipse-tractusx/puris/pull/418))

### Changed

* Fixed check when answering delivery information request from a customer which prevented always to
  answer ([#435](https://github.com/eclipse-tractusx/puris/pull/435))

### Removed

N.A.

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses an API-KEY.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these
  rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (without
  code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with
  and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only not implemented -->
  clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have
  been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place -->
  **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.

Dashboard

* Similar for Create Delivery (here SOME entries are reset but warnings stay) (**block**)

Stocks

* user needs better guidance to click on a stock to update it (else error prone to enter one
  slightly different attribute and Add instead of update)
* Refresh -- update request has been sent successfully. -> more information regarding data transfer needed for user

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v2.0.1](https://github.com/eclipse-tractusx/puris/releases/tag/2.0.1)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs
and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Added backend implementation to CRUD Demand and Capacity
  Notifications ([#415](https://github.com/eclipse-tractusx/puris/pull/415))
* Added ERP response interface ([#418](https://github.com/eclipse-tractusx/puris/pull/418))

### Changed

* Fixed check when answering delivery information request from a customer which prevented always to
  answer ([#435](https://github.com/eclipse-tractusx/puris/pull/435))

### Removed

N.A.

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses an API-KEY.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these
  rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (without
  code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with
  and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only not implemented -->
  clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have
  been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place -->
  **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.

Dashboard

* Similar for Create Delivery (here SOME entries are reset but warnings stay) (**block**)

Stocks

* user needs better guidance to click on a stock to update it (else error prone to enter one
  slightly different attribute and Add instead of update)
* Refresh -- update request has been sent successfully. -> more information regarding data transfer needed for user

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v2.0.1](https://github.com/eclipse-tractusx/puris/releases/tag/2.0.1)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs
and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

* Added Footer

### Changed

Frontend updates

* Labels are now above and not on the border of elements
* updated icons for catalog, negotiations, transfers, logout
* Font update for Role switching elements in stocks and dashboard view
* Handled modal dialog behavior to always let failed validations prevent closing
* Modal Dialog Demand
    * Day is marked as mandatory
    * Reset data when reopening
* Catalog View
    * Updated header itle + usage policy naming (previously Asset Action)
    * Added table view
    * increased responsiveness by loading animation
* Negotiation view
    * Added table view + Subheader
* Logout button now logs out again

Fixed constraints to exactly match on leftOperands during consumer side offer evaluation

### Removed

- EDR Endpoint as removed for edr api usage in appVersion 2.0.0

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses an API-KEY.
See [Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

* User FrontEnd available: Role Company Admin is able to query catalogue and see negotiations and transfers
  But company rules / policies need to be configured upfront in backend (via postman) to enable automatic contract
  negotiations, responsibility lies with Company Admin role
  --> add section in the User Manual describing this and the (legal) importance and responsibility behind defining these
  rules
* Currently only one standard policy per reg. connector / customer instance is supported (more precisely one for DTR,
  one for all submodels), negotiation happens automatically based on this
  --> enhance option to select partner and define specific policies (to be planned in context of BPDM Integration)
  --> UI for specific configuration by dedicated role (e.g. Comp Admin) and more flexible policy configuration (without
  code changes) is needed
* As a non-Admin user I do not have ability to view policies in detail --> transparency for users when interacting with
  and requesting / consuming data via dashboard / views on underlying usage policies to be enhanced
* ContractReference Constraint or configuration of policies specific to one partner only not implemented -->
  clarification of potential reference to "PURIS standard contract" and enabling of ContractReference for 24.08.
* unclear meaning of different stati in negotations --> add view of successfull contract agreeements wrt which data have
  been closed
* current logging only done on info level --> enhance logging of policies (currently only available at debug level)
* in case of non-matching policies (tested in various scenarios) no negotiation takes place -->
  **enhance visualization or specific Error message to user**
* no validation of the Schema "profile": "cx-policy:profile2405" (required to ensure interop with other PURIS apps)

#### Styleguide

Overall

* Brief description at the top of each page describing content would be nice for better user experience.

Dashboard

* Similar for Create Delivery (here SOME entries are reset but warnings stay) (**block**)

Stocks

* user needs better guidance to click on a stock to update it (else error prone to enter one
  slightly different attribute and Add instead of update)
* Refresh -- update request has been sent successfully. -> more information regarding data transfer needed for user

Catalog

* No action possible -> unclear to user when and how user will consume an offer

Negotiations

* Add filters for transparency (bpnl, state)

## [v2.0.0](https://github.com/eclipse-tractusx/puris/releases/tag/2.0.0)

The following Changelog lists the changes. Please refer to the [documentation](docs/README.md) for configuration needs
and understanding the concept changes.

The **need for configuration updates** is **marked bold**.

### Added

- Implementation of the following standards relying on Digital Twins and Industry Core
    - Delivery Information Exchange CX-0118, version 2.0.0
    - Short-Term Material Demand Exchange CX-0120, version 2.0.0
    - Planned Production Output Exchange CX-0121, version 2.0.0
    - Item Stock Exchange CX-0122, version 2.0.0
- Added submodel PartTypeInformation + pull flow of the Catena-X ID for shared assets pattern of the Digital Twin /
  Industry Core KIT.
- Implementation of Digital Twins. **Added Digital Twin Registry (DTR) as dependency**. Used to
    - create and update digital twins for partners
    - query partner materials and determine submodels
- Added Identity Provider (IDP) support for DTR
    - One user for EDC (read)
    - One user for PURIS (manage)
- Frontend updates
    - Reworked whole frontend to use React instead of Vue -> better Styleguide conformity as cx components are used.
    - Updated Dashboard
        - Customer view shows own demand, stock and incoming deliveries. You can select customer partner sites to see
          planned production, stocks and outgoing deliveries.
        - Supplier view shows own planned production, stock and outgoing deliveries. You can select supplier partner
          sites
          to see demand, stocks and incoming deliveries.
        - Added manual create / delete for production, deliveries and demand (stock still separate ui).
        - Added projection of stock from latest stock.
        - Added possibility to pull data from partner for demand, planned production and deliveries.
    - Catalog now uses partners and their EDC url (no freehand check possible anymore)
    - Updated user guide and added it to the frontend (help feature)
- **Data Sovereignty**
    - Added Membership Credential to all access policies.
    - **Added Usage Purpose as mandatory for submodel.**
    - **Added version to usage purpose and framework agreement.**
    - Added consumer side verification of contracts.
- Infrastructure
    - **Digital Twin Registry version 0.4.3 is mandatory**
    - **Update to Tractus-x EDC version 0.7.3**
    - Mock version of IATP compliant MIW for local deployment

### Changed

- Data Sovereignty
    - Updated to be compliant to cx odrl:profile. (No Schema-Validation)
    - **Framework Credential now is mandatory** (removed `backend.frameworkagreement.use`)
- Bump supported EDC version from 0.5.x to 0.7.x
    - Update of EDR flow: Don't use the Http Dynamic Receiver extension anymore as it was removed from EDC 0.7.x. Now
      uses
      Tractus-X EDC EDR v2 version getting a fresh token synchronously. EDR Controller to be removed.
    - Terminate transfers after opening.
    - Enhanced reusage of contracts - but still not always possible.
- Local deployment updated.
    - Version bumps for EDC + switched from in-memory to postgres version.
    - Use one postgres for PURIS, EDC and DTR.
    - Updated keycloak to have a Customer and Supplier realm for DTR IDP configuration.
    - Updated MIW to 0.4.0. Then outcommented MIW as it doesn't support Identity and Trust Protocol (IATP, needed for TX
      EDC 0.7.x) and added Mock-IAM mocking the needed services.
- Integration test postman suite
    - Updated test for EDC > new syntax and models.
    - Added tests for new information (demand, planned production, delivery).
    - Added tests for SubmodelDescriptor Setup in DTR.
    - Refatorings for tests.
- **Master Data handling**:
    - Store Catena-X ID for product twins of the partner in material partner relationship. Needed due to Digital Twin
      shared asset approach.
    - Configuration to either let the backend generate your Catena-X ID or to ship it via interface.

### Removed

- Implementation of CX-0122 version 1.0.0 (Request and Response Endpoint)
- CI: Veracode as license expired

### Known Knowns

#### Security

The Backend is currently secured via API Key while the Frontend already uses an API-KEY. See
[Admin Guide](./docs/admin/Admin_Guide.md) for further information.

#### Upgradeability

As currently no active user was known migrations of data are not yet supported. The chart technically is upgradeable.

#### Data Sovereignty

For productive use the following enhancements are encouraged

- UI to create and manage contract offers and contracts
- possibility to add contract references
- possibility to use multiple Framework or Usage Purpose Constraints in contract policies
- possibility to define contract policies per partner
- user feedback on why negotiations failed (currently refresh runs asynchronously and the admin may only get sufficient
  insights from the logs)

#### Styleguide

Overall

- Brief description at the top of each page describing content would be nice for better user experience.
- Please use different icon for Catalog, Negotiations, Transfers - currently all with
- Logout button does not work
- Logout button has trash symbol (**block**)
- Footer Component missing

Dashboard

- DropDown Headers / Field Headers not correctly placed. Other views / data entry / filter screens to be checked.
- Dashboard currently has larger fond than all other Page Headers -> please unify
- Create Demand - Day is mandatory and should require an asterix
- Create Demand - Upon entering data and closing, SOME (not all) entries are preserved (and so are warnings for
  mandatory fields) --> upon closing and re-opening information should be reset to default. (**block**)
- Similar for Create Delivery (here SOME entries are reset but warnings stay) (**block**)

Stocks

- Switch between Material Stocks and Product Stocks -> same layout adaption as for Dashboard suggested (see above)
- Like the functionality that by clicking on a stock, data gets entered for add/update -> user needs better guidance to
  do this (else error prone to enter one slightly different attribute and Add instead of update)
- Refresh -- update request has been sent successfully. -> more information regarding data transfer needed for user

Catalog

- Usage Policies are called "Asset Action"
- Header Name should be "View Connector Catalog" or "View Partner Catalog"
- No action possible -> unclear to user when and how user will consume an offer
- List shows a couple of items and item view takes up quite some space --> maybe use a table instead to show more items
  in overview
- Delay in loading results and first "No Catalog available..." shown and then load items

Negotiations

- Similar as Catalog
- Add filters for transparency (bpnl, state)

## [v1.0.0](https://github.com/eclipse-tractusx/puris/releases/tag/1.0.0)

### Added

- Initial version implementing CX-0122 version 1.0.0

### Changed

- N/A

### Removed

- N/A

### Security

- N/A

### Known Knowns

The application currently is not compliant to the Catena-X Styleguide. It will be updated for R24.05.
