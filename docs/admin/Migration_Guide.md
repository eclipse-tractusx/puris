# Migration Guide

This migration guide is based on the `chartVersion` of the chart that also bumps the `appVersion` of the application. If you don't rely on the provided helm chart, consider the changes of the chart as mentioned below manually.

<!-- TOC -->
- [Migration Guide](#migration-guide)
  - [Version 7.3.x to 7.4.x](#version-73x-to-74x)
    - [Database changes to support new site designation functionality](#database-changes-to-support-new-site-designation-functionality)
    - [Version 7.2.x to 7.3.x](#version-72x-to-73x)
    - [Database changes for 6.3.0](#database-changes-for-630)
    - [Digital Twin Event API and SingleLevelUsageAsPlanned](#digital-twin-event-api-and-singlelevelusageasplanned)
    - [Aggregated supply chain data is reset](#aggregated-supply-chain-data-is-reset)
    - [IRS Integration view and automatic IRS contract offering](#irs-integration-view-and-automatic-irs-contract-offering)
  - [Version 7.1.x to 7.2.x](#version-71x-to-72x)
    - [Database changes for 6.2.0](#database-changes-for-620)
    - [Automatic update of Digital Twins and partner contract definitions](#automatic-update-of-digital-twins-and-partner-contract-definitions)
    - [Data Exchange Requests and Approvals](#data-exchange-requests-and-approvals)
    - [Validation of the Industry Core message header](#validation-of-the-industry-core-message-header)
    - [Introduction of the IRS adapter](#introduction-of-the-irs-adapter)
    - [Removal of the demonstrator role](#removal-of-the-demonstrator-role)
  - [Version 7.0.x to 7.1.x](#version-70x-to-71x)
    - [Anonymized submodels restricted to own EDC](#anonymized-submodels-restricted-to-own-edc)
  - [Version 6.1.x to 7.0.x](#version-61x-to-70x)
    - [Helm chart migration to Cloudpirates and Postgres update](#helm-chart-migration-to-cloudpirates-and-postgres-update)
    - [Defining a custom postgres user](#defining-a-custom-postgres-user)
    - [Introduction of new submodels](#introduction-of-new-submodels)
  - [Version 6.0.x to 6.1.x](#version-60x-to-61x)
    - [Partner Batch Update Database Migration and routes](#partner-batch-update-database-migration-and-routes)
    - [Create Endpoints for Operational Data return DuplicateEntry Exception](#create-endpoints-for-operational-data-return-duplicateentry-exception)
  - [Version 5.0.x to 6.0.x](#version-50x-to-60x)
    - [The endpoint for Material Partner Relations was changed](#the-endpoint-for-material-partner-relations-was-changed)
  - [Version 4.2.x to 5.0.x](#version-42x-to-50x)
    - [StockView Controller Needs Mandatory Parameter for Routes material-stocks and product-stocks](#stockview-controller-needs-mandatory-parameter-for-routes-material-stocks-and-product-stocks)
  - [Version 4.1.x to 4.2.x](#version-41x-to-42x)
    - [Suppress Contract Creation for Digital Twin Registry (DTR)](#suppress-contract-creation-for-digital-twin-registry-dtr)
  - [Version 4.0.x to 4.1.x](#version-40x-to-41x)
    - [Database changes to support new notification functionality](#database-changes-to-support-new-notification-functionality)
  - [Version 3.0.x to 4.0.x](#version-30x-to-40x)
    - [Moving IDP related configuration to its own section](#moving-idp-related-configuration-to-its-own-section)
    - [Adding Liquibase Database Migrations](#adding-liquibase-database-migrations)
  - [Version 2.8.x to 3.0.x](#version-28x-to-30x)
    - [Fix of NameOverride](#fix-of-nameoverride)
    - [Adding YAML Anchor for Frontend URL](#adding-yaml-anchor-for-frontend-url)
    - [Handling of Protocols HTTP and HTTPS](#handling-of-protocols-http-and-https)
    - [CORS allowed origins](#cors-allowed-origins)
    - [Conformance to CX-0002 "Digital Twins in Catena-X"](#conformance-to-cx-0002-digital-twins-in-catena-x)
      - [TASK Asset update](#task-asset-update)
      - [TASK Shell \& Submodel Descriptor Updates](#task-shell--submodel-descriptor-updates)
    - [Further Improvements](#further-improvements)
  - [Version 2.8.x to Version 2.9.0](#version-28x-to-version-290)
  - [Older Versions](#older-versions)
  - [NOTICE](#notice)
<!-- TOC -->

## Version 7.3.x to 7.4.x

In chart version `7.4.x` the app version is bumped to `6.4.x`. The provided chart and container perform a database migration following the liquibase file [changelog-6.4.0.yaml](/backend/src/main/resources/db/changelog/changelog-6.x/changelog-6.4.0.yaml). In case you use a custom image or other migration tools, derive changes from that file.

### Database changes to support new site designation functionality

To enable the designation of sites as `demanding` or `producing` per material and partner the following database changes are required:

- new table `material_partner_relation_own_producing_sites`
- new table `material_partner_relation_own_demanding_sites`

The changes will be applied automatically by liquibase if you are using the recommended configuration.

## Version 7.2.x to 7.3.x

In chart version `7.3.x` the app version is bumped to `6.3.x`. The provided chart and container perform a database migration following the liquibase file [changelog-6.3.0.yaml](/backend/src/main/resources/db/changelog/changelog-6.x/changelog-6.3.0.yaml). In case you use a custom image or other migration tools, derive changes from that file.

### Aggregated supply chain data is reset

Aggregated supply chain data is now linked to the IRS job that produced it, and new results replace previous ones for the same source disruption and material ([#1280](https://github.com/eclipse-tractusx/puris/pull/1280)). To introduce this, the migration deletes all existing aggregated supply chain data.

### Digital Twin Event API and SingleLevelUsageAsPlanned

With version 6.3.0 PURIS exchanges `ConnectToChild` events of the Digital Twin Event API and provides the new `SingleLevelUsageAsPlanned` submodel. For this, new EDC assets are registered on startup and product Digital Twins get an additional submodel descriptor. Events are sent when a material relation is created or updated.

The "MigrationTaskCommandLineRunner" updates the Digital Twins, creates the missing contract definitions for existing partners and sends `ConnectToChild` events for all existing material relations to the respective suppliers on application start, so that they can provide their `SingleLevelUsageAsPlanned` data.

> [!note] Please make sure to verify that the affected Digital Twins were successfully updated. Events that could not be sent, e.g. because a supplier doesn't support the Digital Twin Event API yet, are logged but don't fail the migration. Suppliers that upgrade later only receive events for relations created or updated afterwards.

### Automatic IRS contract offering

If the IRS adapter is enabled, PURIS now registers an EDC asset for your IRS's recursive notification API on startup, offered to all Catena-X members. If this asset is already provided by other means, set `backend.puris.irsadapter.registerasset` to `false`.

## Version 7.1.x to 7.2.x

In chart version `7.2.x` the app version is bumped to `6.2.x`. The provided chart and container perform a database migration following the liquibase file [changelog-6.2.0.yaml](/backend/src/main/resources/db/changelog/changelog-6.x/changelog-6.2.0.yaml). In case you use a custom image or other migration tools, derive changes from that file.

### Automatic update of Digital Twins and partner contract definitions

Version 6.2.0 adds the PartTypeInformation 2.0.0 submodel and the Data Exchange Request API. The "MigrationTaskCommandLineRunner" updates all Digital Twins and creates the missing contract definitions for existing partners on application start. Existing policies and contract definitions are not modified.

> [!note] Please make sure to verify that the migration was successful. Errors are logged by the backend and stored in the `errors` column of the `migration_task` table.

Further, related notification ids of received notifications are no longer stored and are deleted during the migration.

### Introduction of the IRS adapter

Version 6.2.0 introduces an optional adapter to an external Item Relationship Service (IRS), which must be provided by you. It is disabled by default and configured via `backend.puris.irsadapter`. Refer to the [Admin Guide](Admin_Guide.md#configure-irs-adapter) for details.

### Removal of the demonstrator role

The demonstrator data injection and the property `backend.puris.demonstrator.role` were removed ([#1132](https://github.com/eclipse-tractusx/puris/pull/1132)). You can remove it from your configuration.

## Version 7.0.x to 7.1.x

### Anonymized submodels restricted to own EDC

The anonymized submodels (`DeliveryInformationAnonymized`, `PlannedProductionOutputAnonymized`, `ItemStockAnonymized`) are now only consumable via your own EDC, so that other applications can retrieve them on your behalf, but partners can no longer pull them directly through their own EDC.

To achieve this:

- the submodel descriptors' `href` now additionally contains the requesting partner's BPNL as a path segment
- the backend validates the `edc-bpn` header of incoming requests to these submodels against its own BPNL and rejects any mismatch with `403 Forbidden`
- the access policy for these submodel assets now needs to restrict access to your own BPNL instead of the partner's BPNL

The "MigrationCommandLineRunner" will automatically update the affected Digital Twins with the new `href` format on application start, so no manual DTR changes are required.

> [!note] Please make sure to verify that the affected Digital Twins were successfully updated, and that the access policy of the anonymized submodel assets has been adjusted to your own BPNL.

## Version 6.1.x to 7.0.x

### Helm chart migration to Cloudpirates and Postgres update

With release 7.0.0 the helm charts were updated to use cloudpirates instead of bitnami. This is breaking and prevents the use of helm upgrade. In addition the postgres version was upgraded to 18.0.0.

Please consult the [community guide](https://github.com/eclipse-tractusx/tutorial-resources/blob/main/migration-guides/GENERIC_POSTGRESQL_MIGRATION_GUIDE.md) on how to manually migrate to the new chart version.

> [!WARNING] 
> The current iteration of the migration guide does not create a custom user. Instead the postgres super user is used. We recommend defining a customer user as explained in the following chapter.

Additionally, the new chart changed the configuration for the postgres port.

previous configuration:

```yaml
service:
  ports:
    postgresql: 5432
```

new configuration:

```yaml
service:
  port: 5432
```

### Defining a custom postgres user

In addition to the changes outlined in the linked migration guide, defining a custom user requires the following new values:

```yaml
postgresql:
  customUser:
    name: "puris" # needs to be different from the super user
    database: "puris" # needs to be different from the default database name
    password: "password" # auto generated if left empty

    # optional additional properties
    existingSecret: "my-secret" # existing secret to use. can also use the same name as auth.existingSecret
    secretKeys:
      name: "name" # defaults to CUSTOM_USER
      database: "database" # defaults to CUSTOM_DB
      password: "password" # defaults to CUSTOM_PASSWORD
```

### Introduction of new submodels

With version 7.0.0 the following new submodels were introduced:

- Delivery Information Anonymized
- Planned Production Output Anonymized
- Item Stock Anonymized

The newly added "MigrationCommandLineRunner" should automatically handle the update of the affected Digital Twins on application start.

> [!note] Please make sure to verify that the affected Digital Twins were successfully updated.

## Version 6.0.x to 6.1.x

### Partner Batch Update Database Migration and routes

In chart version `6.1.x` the app version is bumped to `5.1.x`. Version `5.1.0` introduced the [batch feature](https://github.com/eclipse-tractusx/puris/issues/1103). It persists batch runs and their entries to inform administrators about success and errors when mass pulling partner data for material, partners, information and direction.

The provided chart and container perform a database migration following the liquibase file [changelog-5.1.0.yaml](/backend/src/main/resources/db/changelog/changelog-5.x/changelog-5.1.0.yaml). In case you use a custom image or other migration tools, derive changes from that file.

Further the backend now additionally exposes an api for `batch/update-partner-data`. Refer to the [open-api definition](/docs/api/openAPI.yaml) for further information.

### Create Endpoints for Operational Data return DuplicateEntry Exception

To allow the frontend to handle duplicate data more interactively (see [feature 981](https://github.com/eclipse-tractusx/puris/issues/981)), the following `POST` endpoints will throw a DuplicateEntryException:

- `demand`
- `production`
- `delivery`
- `stockView/product-stocks`
- `stockView/material-stocks`

This is not breaking but may be considered.

## Version 5.0.x to 6.0.x

### The endpoint for Material Partner Relations was changed

In case you used the backend route `materialpartnerrelations` to create new material partner relations you need to update your API calls. Instead of query paramaters the endpoint now expects the material partner relations as a json body.

The following is an example of such a body:

```json
{
  "partnerBpnl": "BPNL1234567890ZZ",
  "ownMaterialNumber": "MNR-7307-AU340474.002",
  "partnerMaterialNumber": "MNR-8101-ID146955.001",
  "partnerSuppliesMaterial": true,
  "partnerBuysMaterial": false
}
```

Please note that with this change the properties `partnerCxNumber` and `nameAtManufacturer` were removed from the creation payload.

For further documentation of the changed endpoint please refer to the swagger-ui hosted at `your-backend-address/catena/swagger-ui/index.html` or the [latest version hosted at the api hub.](https://eclipse-tractusx.github.io/api-hub/puris/)

## Version 4.2.x to 5.0.x

### StockView Controller Needs Mandatory Parameter for Routes material-stocks and product-stocks

In case you made use of the backend routes `stockView/material-stocks` or `stockView/product-stocks`, both now need a mandatory parameter `ownMaterialNumber` accepting the base64 encoded material number (same as for production, demand and delivery). This is done to harmonize the API and fix [issue#979](https://github.com/eclipse-tractusx/puris/issues/979).

Due to low usage volumes, we decided to not keep this part downward compatible.

Please refer to the swagger-ui hosted at `your-backend-address/catena/swagger-ui/index.html` or the [latest version hosted at the api hub.](https://eclipse-tractusx.github.io/api-hub/puris/)

## Version 4.1.x to 4.2.x

### Suppress Contract Creation for Digital Twin Registry (DTR)

The property `puris.backend.dtr.edc.asset.register` steers the creation of a DTR asset created during startup and the contract definition during partner onboarding. If set to false, these steps are suppressed. This allows adopters to run the application on enablement services used by other applications. 

## Version 4.0.x to 4.1.x

### Database changes to support new notification functionality

To enable the new forwarding and resolving functionality of notifications as well as align with the standard the following database changes are made:

- new field `resolving_measure_description` added
- `source_notification_id` renamed to `source_disruption_id`
- `related_notification_id` removed
- new table `notification_related_notification_ids`

All field changes apply to the tables `own_demand_and_capacity_notification` as well as `reported_demand_and_capacity_notification`.

The changes will automatically be applied by Liquibase if you've followed the instructions of the previous migration.

**YOUR TASK**: Due to the incomplete implementation of notifications in the old release it is not guaranteed that previously received or sent notifications are valid. If you have already used notifications verify that they are valid.

## Version 3.0.x to 4.0.x

### Moving IDP related configuration to its own section

With the overhaul of the authentication, the IDP values are now used by frontend and backend both. As a result all values of `frontend.puris.keycloak` were moved to the `idp` section.

Due to the new authentication the IDP configuration is no longer optional and the `idp.disabled` property is no longer supported

**YOUR TASK**: Move all keys except `disabled` of `frontend.puris.keycloak` to the new idp section.

### Adding Liquibase Database Migrations

With chart version 4.0.0 you can use the automatic migrations provided
via [backend](../../backend/src/main/resources/db/changelog).

To do so, set `backend.puris.jpa.hibernate.ddl-auto` to `validate`.

With this release the field `last_updated_on_date_time` is added to following relations

- `own_delivery`
- `own_demand`
- `own_production`

Further for `appVersion = 3.1.0` the database schema has been used as baseline.

## Version 2.8.x to 3.0.x

*This migration guide covers the changes provided from [appVersion 3.0.0 to appVersion 3.1.0](https://github.com/eclipse-tractusx/puris/compare/3.0.0...3.1.0).*

### Fix of NameOverride

`nameOverride` has been implemented incorrectly so that has not been considered in the templates ([pr#856](https://github.com/eclipse-tractusx/puris/pull/856)).

As this change is a breaking change (label selectors are immutable) during migrations version [`2.9.0`](#version-28x-to-version-290) SHOULD NOT be used.

The chart in version 3.0.x deletes the `Deployment` resources of the frontend and backend once pre-upgrade via hook.
This means that the application has a (small downtime).

Please note that chart version `3.0.0` had a bug not considering `backend.fullnameOverride`, `frontend.fullnameOverride` and the release name (see [pr#885](https://github.com/eclipse-tractusx/puris/pull/884)).

In case your chart relies on the `fullnameOverride` option, it may be that all chart upgrades, will delete your deployments first.

### Adding YAML Anchor for Frontend URL

There has already been a YAML anchor for the backend url (`global.domain.backend.ingress`).
Now the chart also provides a YAML anchor for the frontend url (`global.domain.frontend.ingress`).

**YOUR TASK**: Consider switching to the new syntax. Your old syntax still works.

### Handling of Protocols HTTP and HTTPS

The default values have been inconsistent. Thus, now `https` is used for defaults.
For Frontend and Backend related urls, the protocol will be defaulted if missing.

**YOUR TASK**: This is just an improvement for fail safety. If your deployment works, you already used a protocol.

### CORS allowed origins

The allowed origins in the backend now must be configured to the frontend. This is an increase in security and has been introduced with the websocket to feedback information to the frontend dynamically (see [pr#847](https://github.com/eclipse-tractusx/puris/pull/847)).

**YOUR TASK**: You need to configure `backend.puris.allowedOrigins` according to your frontend's ingress address. Please consider the [YAML anchor](#adding-yaml-anchor-for-frontend-url).

### Conformance to CX-0002 "Digital Twins in Catena-X"

We noticed issues in the conformance to digital twins, as you can see in the following PRs:

- fix(submodel-endpoints): throw 501 for operations not implemented [#850](https://github.com/eclipse-tractusx/puris/pull/850)
- fix: expose and contract submodels following CX-0002 [#849](https://github.com/eclipse-tractusx/puris/pull/849)
- fix(dtr): register dtr asset with api/v3 prefix [#824](https://github.com/eclipse-tractusx/puris/pull/824)

This results in the following changes:

- the edc asset of the digital twin registry needs to have `api/v3` appended to `dataAddress.baseUrl`
- the submodel urls have been incorrect for two reasons:
  - all (except for `PartTypeInstance`) had a trailing `/` that must be removed in shell descriptors field `href`.
  - the path segment `submodel` is missing at the end of the shell descriptor's field `href`.

During the fixes, we changed some configurations:

- `backend.puris.dtr.url` now needs to contain the suffix for the v3 api (`/api/v3`)

**YOUR TASK**: You need to update `backend.puris.dtr.url`. We don't provide a migration for the DTR or the EDC. 
Thus, you need to do the following things manually: 

- Terminate existing contracts for the Digital Twin Registry that have been created by PURIS FOSS.
- Follow the instructions in the subchapter

#### TASK Asset update

Either delete the submodel asset for the DTR manually or update according to the definition mentioned above.
If you delete it,

- restart PURIS to create the EDC assets with the correct paths and corresponding contract defintions
- re-register (PUT with the same information) the `material partner reeelationships` (NOTE: read next task first) 

Note: You can identify the asset for the DTR using the `assetId` = `DigitalTwinRegistry@<your BPNL>`.

#### TASK Shell & Submodel Descriptor Updates

You can manually update all Shell and Submodel Descriptors or remove the ones managed by PURIS FOSS.
If you delete them,

- restart PURIS to create the assets with the correct paths and corresponding contract defintions
- re-register (PUT with the same information) the `material partner relationships` (NOTE: read next task first) so that PURIS FOSS creates the Submodel Descriptors with the latest asset Ids and correct paths.

Note: You can determine the technical identifiers for your twins using the following information:

- material (inbound) twin:  See `MaterialPartnerRelationship.partnerCXNumber`
- product (outbound) twin: See `DigitalTwinMapping.productTwinId`

### Further Improvements

- The `jpa.hibernate.ddl-auto` setting is set to update only (don't drop tables) and parameter is passthroughed correctly ([pr#838](https://github.com/eclipse-tractusx/puris/pull/838))

## Version 2.8.x to Version 2.9.0

Chart version 2.9.0 has been incorrectly labeled as non-breaking (see issue). 

It is NOT RECOMMENDED to be used. Instead, refer to migration to [Version 3.0.0](#version-28x-to-version-300).

## Older Versions

[TRG 2.09](https://eclipse-tractusx.github.io/docs/release/trg-1/trg-1-09) has been introduced with R25.06. Thus, no migration guidelines are provided for older versions.

## NOTICE

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2024 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/puris
