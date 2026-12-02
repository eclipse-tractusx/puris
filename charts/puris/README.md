# puris

![Version: 7.4.0](https://img.shields.io/badge/Version-7.4.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 6.4.0](https://img.shields.io/badge/AppVersion-6.4.0-informational?style=flat-square)

A helm chart for Kubernetes deployment of PURIS

**Homepage:** <https://github.com/eclipse-tractusx/puris>

## Prerequisites
- Kubernetes 1.19+
- Helm 3.2.0+

## Install

To install the chart with the release name `puris`:

```shell
helm repo add tractusx-dev https://eclipse-tractusx.github.io/charts/dev
helm install puris tractusx-dev/puris
```
To install the helm chart into your cluster with your values:

```shell
helm install -f your-values.yaml puris tractusx-dev/puris
```

To use the helm chart as a dependency:

```yaml
dependencies:
  - name: puris
    repository: https://eclipse-tractusx.github.io/charts/dev
    version: YOUR_VERSION
```

## Source Code

* <https://github.com/eclipse-tractusx/puris>

## Requirements

| Repository | Name | Version |
|------------|------|---------|
| oci://registry-1.docker.io/cloudpirates | postgresql(postgres) | 0.18.3 |

## Configuration Quick Guides

Consider these quick guides for specific topics.

### Authentication

Two sections are relevant:

- postgresql.auth - define a superuser with custom name
- postgresql.customUser - define a custom non-root user (optional but **recommended**)

All templates allow to overwrite values, if the respective key is overwritten

```yaml
postgresql:
  auth:
    existingSecret: "admin-secret-name" # will be used / created and overriden
    database: "postgres" # will override
    username: "postgres" # will override
    password: "your-admin-password-eg-from-vault" # will override
  customUser:
    existingSecret: "custom-secret-name" # will be used / created and overriden
    database: "puris" # will override
    name: "puris" # will override
    password: "your-customer-user-password-eg-from-vault" # will override
```

To support the previous mechanism, a catch all secret may be created if `postgresql.auth.existingSecret` is set.It also contains the customUser information, if customUser has name or existingSecret (also same name is considered).

### Autocreation of Separate Secrets (**RECOMMENDED**)

This yaml

```yaml
postgresql:
 auth:
    existingSecret: ""
    database: "postgres"
    username: "postgres".
    password: "1"
  customUser:
    existingSecret: ""
    name: "puris"
    database: "puris"
    password: ""
```

Results in two secret:

- `{Release Name}-postgresql` updated with `postgres-password`.
- `{Release Name}-postgresql-custom-user-credentials` updated with `CUSTOM_PASSWORD`, `CUSTOM_USER`, `CUSTOM_DB`.

### Reusage and Update of Secrets

Beside the following options, for existingSecrets, also specific secretKeys may be used.

For `postgresql.auth` the following keys may be specified:

- `adminPasswordKey`: default `postgres-password`

For `postgresql.customUser` the following keys may be specified:

- `name`: default `CUSTOM_USER`
- `password`: default `CUSTOM_PASSWORD`
- `database`: default `CUSTOM_DB`

> [!note]
> If postgres is disabled (`postgresql.enabled: false`), no secret for postgres is created, then the secret for the backend is created based on the `backend.puris.datasource.password` value.

#### Option A: Existing admin secret with automatically created custom user secret

This yaml

```yaml
postgresql:
 auth:
    existingSecret: "existing"
    database: "postgres"
    username: "postgres".
    password: "1"
  customUser:
    existingSecret: ""
    name: "puris"
    database: "puris"
    password: ""
```

Results in two secret:

- `existing` secret updated with `postgres-password`.
- `{Release Name}-postgresql-custom-user-credentials` secret updated with `CUSTOM_PASSWORD`, `CUSTOM_USER`, `CUSTOM_DB`.

#### Option B: Existing custom user secret with automatically created admin secret

This yaml

```yaml
postgresql:
 auth:
    existingSecret: ""
    database: "postgres"
    username: "postgres".
    password: "1"
  customUser:
    existingSecret: "existing"
    name: "puris"
    database: "puris"
    password: ""
```

Results in two secret:

- `{Release Name}-postgresql` updated with `postgres-password`, `host`, `port`, `username`, `database`, `uri`.
- `existing` secret updated with `CUSTOM_PASSWORD`, `CUSTOM_USER`, `CUSTOM_DB`.

#### Option C: Shared Existing Secret

> [!note]
> This represents the old way and is **NOT RECOMMENDED**.

This yaml

```yaml
postgresql:
 auth:
    existingSecret: "existing"
    database: "postgres"
    username: "postgres".
    password: "1"
  customUser:
    existingSecret: "existing"
    name: "puris"
    database: "puris"
    password: ""
```

Results in one secret (`existing`) that will be updated with the `postgres-password`, `CUSTOM_PASSWORD`, `CUSTOM_USER`, `CUSTOM_DB`.

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| backend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution | list | `[{"podAffinityTerm":{"labelSelector":{"matchExpressions":[{"key":"app.kubernetes.io/name","operator":"DoesNotExist"}]},"topologyKey":"kubernetes.io/hostname"},"weight":100}]` | Rules for the scheduler to find a pod |
| backend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.labelSelector.matchExpressions | list | `[{"key":"app.kubernetes.io/name","operator":"DoesNotExist"}]` | Matching Expressions as key and operators for the pod affinity |
| backend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.topologyKey | string | `"kubernetes.io/hostname"` | Topology key of the Kubernetes cluster |
| backend.autoscaling.enabled | bool | `false` | Enable or disable the autoscaling of pods |
| backend.env | object | `{}` | Extra environment variables that will be passed onto the backend deployment pods |
| backend.image.pullPolicy | string | `"IfNotPresent"` | THe policy for the image pull process |
| backend.image.repository | string | `"tractusx/app-puris-backend"` | Repository of the docker image |
| backend.image.tag | string | `""` | Overrides the image tag whose default is the chart appVersion. |
| backend.imagePullSecrets | list | `[]` | List of used secrets |
| backend.ingress.annotations | object | `{"kubernetes.io/ingress.class":"nginx","nginx.ingress.kubernetes.io/backend-protocol":"HTTP","nginx.ingress.kubernetes.io/force-ssl-redirect":"true","nginx.ingress.kubernetes.io/ssl-passthrough":"true"}` | Annotations for the Ingress controller |
| backend.ingress.annotations."kubernetes.io/ingress.class" | string | `"nginx"` | Kubernetes Ingress class annotation for direct bindings |
| backend.ingress.annotations."nginx.ingress.kubernetes.io/backend-protocol" | string | `"HTTP"` | The backend protocol type (e.g. HTTP) |
| backend.ingress.annotations."nginx.ingress.kubernetes.io/force-ssl-redirect" | string | `"true"` | Force redirects from HTTP to HTTPS |
| backend.ingress.annotations."nginx.ingress.kubernetes.io/ssl-passthrough" | string | `"true"` | Pass SSL traffic to the backend ports |
| backend.ingress.enabled | bool | `false` | Enable the Ingress |
| backend.ingress.hosts | list | `[{"host":"your-backend-host-address.com","paths":[{"path":"/","pathType":"ImplementationSpecific"}]}]` | Hosts for the Ingress controller |
| backend.ingress.tls | list | `[]` | TLS certificates for the Ingress controller |
| backend.livenessProbe | object | `{"failureThreshold":1,"initialDelaySeconds":0,"periodSeconds":5,"successThreshold":1,"timeoutSeconds":1}` | Checks whether a pod is alive or not |
| backend.livenessProbe.failureThreshold | int | `1` | Number of failures (threshold) for a liveness probe |
| backend.livenessProbe.initialDelaySeconds | int | `0` | Delay in seconds after which an initial liveness probe is checked |
| backend.livenessProbe.periodSeconds | int | `5` | Wait time in seconds between liveness probes |
| backend.livenessProbe.successThreshold | int | `1` | Number of trys until a pod is marked alive |
| backend.livenessProbe.timeoutSeconds | int | `1` | Timeout in seconds of the liveness probe |
| backend.nameOverride | string | `""` | Possibility to override the name |
| backend.nodeSelector | object | `{}` | Constrains for the node selector |
| backend.podAnnotations | object | `{}` | Annotations added to a running pod |
| backend.podSecurityContext | object | `{"fsGroup":3000,"runAsGroup":3000,"runAsUser":8877,"seccompProfile":{"type":"RuntimeDefault"}}` | Added security contexts for a pod |
| backend.podSecurityContext.fsGroup | int | `3000` | The owner for volumes and any files created within volumes will belong to this guid |
| backend.podSecurityContext.runAsGroup | int | `3000` | Processes within a pod will belong to this guid |
| backend.podSecurityContext.runAsUser | int | `8877` | Runs all processes within a pod with a special uid |
| backend.podSecurityContext.seccompProfile.type | string | `"RuntimeDefault"` | Restrict a Container's Syscalls with seccomp |
| backend.puris.allowedOrigins | list | `["your-frontend-host-address.com"]` | Allowed origins for the frontend. Must contain protocol (http/https). If protocol is missing, it's defaulted based on ingress configuration. |
| backend.puris.api.key | string | `"test"` | The API key of the PURIS application |
| backend.puris.api.rootDir | string | `"/catena"` | The root directory of the API |
| backend.puris.baseurl | string | `"your-backend-host-address.com"` | Base url of the PURIS backend. Must contain protocol (http/https). If protocol is missing, it's defaulted based on ingress configuration. |
| backend.puris.batch.partnerdataupdate.cleanup.cron | string | `"0 0 4 * * *"` | cron expression for cleanup (default: daily at 04:00) |
| backend.puris.batch.partnerdataupdate.cleanup.enabled | bool | `true` | toggle cleanup scheduler |
| backend.puris.batch.partnerdataupdate.cleanup.retentiondays | int | `30` | number of days after which the old batch runs are removed |
| backend.puris.batch.partnerdataupdate.cron | string | `"0 0 9 * * *"` | cron for spring @Scheduled batch, default daily at 9.00 |
| backend.puris.batch.partnerdataupdate.enabled | bool | `true` | if true, the partner data update is triggered for all materials and partners onboarded; else not. |
| backend.puris.dataexchangerequestapi.apiassetid | string | `"dataexchangerequestapi-api-asset"` | Asset ID for Data Exchange Request API |
| backend.puris.datasource.driverClassName | string | `"org.postgresql.Driver"` | Driver class name of the database |
| backend.puris.datasource.password | string | `""` | Password for the database user. Ignored if postgres.enabled is true. |
| backend.puris.datasource.url | string | `"jdbc:postgresql://postgresql-name:5432/puris-database"` | URL of the database. Ignored if postgres.enabled is true. |
| backend.puris.datasource.username | string | `"db-user"` | Username of the database. Ignored if postgres.enabled is true. |
| backend.puris.daysofsupplysubmodel.apiassetid | string | `"daysofsupply-api-asset"` | Asset ID for DaysOfSupplySubmodel API |
| backend.puris.deliveryanonymizedsubmodel.apiassetid | string | `"deliveryanonymizedsubmodel-api-asset"` | Asset ID for DeliveryAnonymizedSubmodel API |
| backend.puris.deliverysubmodel.apiassetid | string | `"deliverysubmodel-api-asset"` | Asset ID for DeliverySubmodel API |
| backend.puris.demandsubmodel.apiassetid | string | `"demandsubmodel-api-asset"` | Asset ID for DemandSubmodel API |
| backend.puris.digitaltwineventapi.apiassetid | string | `"digitaltwineventapi-api-asset"` | Asset ID for Digital Twin Event API |
| backend.puris.dtr.edc.asset.register | bool | `true` | Flag allows to skip asset and contract definition for digital twin registry in the edc. To be used if another product provides access to the digital twin registry that includes the puris users (allow access to all CX Members). if true, PURIS FOSS creates a digitalTwinRegistry by convention and allows access on partner level if false, see above. |
| backend.puris.dtr.idp.clients.edc.id | string | `"FOSS-EDC-CLIENT"` | id of the client that has a service account with roles to view the DTR. Used by the application to create DTR asset in the edc with read only access. See Admin Guide. Mandatory if backend.puris.dtr.idp.enabled = true. |
| backend.puris.dtr.idp.clients.edc.secret.alias | string | `"path/secret-name"` | alias for the vault used by the EDC in which the secret is stored. Mandatory if backend.puris.dtr.idp.enabled = true. |
| backend.puris.dtr.idp.clients.puris.id | string | `"FOSS-PURIS-CLIENT"` | id of the client that has a service account with roles to manage the DTR. Used by the application to create and update digital twins. See Admin Guide. Mandatory if backend.puris.dtr.idp.enabled = true. |
| backend.puris.dtr.idp.clients.puris.secret | string | `""` | secret of the client with write access (no vault alias). No default value will be created if empty. Mandatory if backend.puris.dtr.idp.enabled = true. |
| backend.puris.dtr.idp.enabled | bool | `true` | enables the usage of the IDP for the DTR. |
| backend.puris.dtr.idp.tokenurl | string | `"https://keycloak-service.com/realms/your-realm/openid-connect/token"` | token url of the idp for your specific realm. May be different to other idp token url in this config. Must contain protocol (http/https). Mandatory if backend.puris.dtr.idp.enabled = true. |
| backend.puris.dtr.url | string | `"https://localhost:4243/api/v3"` | Endpoint for DTR including api/v3 prefix. Must contain protocol (http/https). |
| backend.puris.edc.controlplane.host | string | `"172.17.0.2"` |  |
| backend.puris.edc.controlplane.key | string | `"password"` | Key for the EDC control plane |
| backend.puris.edc.controlplane.management.url | string | `"https://your-edc-address:8181/management"` | Url to the EDC controlplane management of the edc. Must contain protocol (http/https). |
| backend.puris.edc.controlplane.protocol.url | string | `"https://your-edc-address:8184/api/v1/dsp"` | Url to the EDC controlplane protocol API of the edc. Must contain protocol (http/https). |
| backend.puris.edc.dataplane.public.url | string | `"https://your-data-plane:8285/api/public/"` | Url of one of your data plane's public api. Must contain protocol (http/https). |
| backend.puris.erpadapter.authkey | string | `"x-api-key"` | The auth key to be used on your ERP adapter's request api |
| backend.puris.erpadapter.authsecret | string | `""` | The auth secret to be used on your ERP adapter's request api. Reused from existing secret. Secret key "puris-erpadapter-authsecret". |
| backend.puris.erpadapter.enabled | bool | `false` | Toggles usage of the ERP adapter |
| backend.puris.erpadapter.refreshinterval | int | `720` | Interval between two requests to the erp adapter for the same issue (minutes) |
| backend.puris.erpadapter.timelimit | int | `7` | Period since last received partner request after which no more new update requests to the erp adapter will be sent (days) |
| backend.puris.erpadapter.url | string | `"https://my-erpadapter:8080"` | The url of your ERP adapter's request api. Must contain protocol (http/https). |
| backend.puris.existingSecret | string | `"secret-puris-backend"` | Secret for backend passwords. For more information look into 'backend-secrets.yaml' file. |
| backend.puris.frameworkagreement.credential | string | `"DataExchangeGovernance"` | The name of the framework agreement. Starting with Uppercase and using CamelCase. |
| backend.puris.frameworkagreement.version | string | `"1.0"` | The version of the framework agreement, NEEDS TO BE PUT AS "STRING"! |
| backend.puris.generatematerialcatenaxid | bool | `true` | Flag that decides whether the auto-generation feature of the puris backend is enabled. Since all Material entities are required to have a CatenaX-Id, you must enter any pre-existing CatenaX-Id via the materials-API of the backend, when you are inserting a new Material entity to the backend's database. If a CatenaX-Id was not assigned to your Material so far, then this feature can auto-generate one randomly. In a real-world-scenario, you must then use this randomly generated CatenaX-Id for the lifetime of that Material entity. |
| backend.puris.irsadapter | object | `{"adminauthsecret":"my-irs-admin-secret","authkey":"x-api-key","authsecret":"","enabled":false,"job":{"polldelayseconds":300},"queue":{"backoffmultiplier":2,"initialretrydelayseconds":30,"maxattempts":5,"maxretrydelayseconds":3600,"pollintervalseconds":30},"registerasset":true,"url":"https://my-irs-url:8080"}` | Configuration for the IRS adapter. The IRS adapter is used to send requests to the IRS for data exchange. The IRS is not part of the PURIS application and must be provided by the user. Please note that in addition to enabled = true, the IRS url must be specified and the adminauthsecret must be set correctly for the IRS adapter to be active. |
| backend.puris.irsadapter.adminauthsecret | string | `"my-irs-admin-secret"` | The auth secret to be used on your IRS adapter's request api. The secret requires admin permissions. Reused from existing secret. Secret key "puris-irsadapter-adminauthsecret". |
| backend.puris.irsadapter.authkey | string | `"x-api-key"` | Header key used for IRS API authentication. |
| backend.puris.irsadapter.authsecret | string | `""` | The auth secret to be used on your IRS adapter's request api for non-admin requests. Optional - if omitted, the adminauthsecret is used instead. Reused from existing secret. Secret key "puris-irsadapter-authsecret". |
| backend.puris.irsadapter.enabled | bool | `false` | Toggles usage of the IRS adapter |
| backend.puris.irsadapter.job.polldelayseconds | int | `300` | Delay (in seconds) before polling an IRS job's status, both for the first poll after job creation succeeds and for every subsequent poll while the job is still in progress. |
| backend.puris.irsadapter.queue.backoffmultiplier | int | `2` | Multiplier applied to the retry delay after each failed attempt. |
| backend.puris.irsadapter.queue.initialretrydelayseconds | int | `30` | Delay (in seconds) before the first retry of a failed queued IRS request. |
| backend.puris.irsadapter.queue.maxattempts | int | `5` | Maximum number of attempts (including the first) made for a queued IRS request before it is marked permanently failed. |
| backend.puris.irsadapter.queue.maxretrydelayseconds | int | `3600` | Upper bound (in seconds) on the delay between two attempts of a queued IRS request. |
| backend.puris.irsadapter.queue.pollintervalseconds | int | `30` | How often (in seconds) the IRS request queue worker checks for due requests. |
| backend.puris.irsadapter.registerasset | bool | `true` | Registers the EDC asset for the IRS recursive notification API, so that IRS instances of all Catena-X members can send recursive requests to your IRS. |
| backend.puris.irsadapter.url | string | `"https://my-irs-url:8080"` | Base URL of the external IRS service. Must contain protocol (http/https). |
| backend.puris.irsrecursivenotification.apiassetid | string | `"irsrecursivenotification-api-asset"` | Asset ID for IRS Recursive Notification API |
| backend.puris.itemstockanonymizedsubmodel.apiassetid | string | `"itemstockanonymizedsubmodel-api-asset"` | Asset ID for ItemStockAnonymizedSubmodel API |
| backend.puris.itemstocksubmodel.apiassetid | string | `"itemstocksubmodel-api-asset"` | Asset ID for ItemStockSubmodel API |
| backend.puris.jpa.hibernate.ddl-auto | string | `"validate"` | Initialises SQL database with Hibernate property "update" to allow Hibernate to add things to schema so that it doesn't drop tables. Since 3.2.0 migrations are provided via liquibase; if you want to use that feature, set to validate or none. |
| backend.puris.jpa.properties.hibernate.enable_lazy_load_no_trans | bool | `true` | Enables "Lazy load no trans" property to fetch of each lazy entity to open a temporary session and run inside a separate transaction |
| backend.puris.notification.apiassetid | string | `"notification-api-asset"` | Asset ID for Notification API |
| backend.puris.own.bpna | string | `"BPNA4444444444ZZ"` | Own BPNA of the EDC |
| backend.puris.own.bpnl | string | `"BPNL4444444444XX"` | Own BPNL of the EDC |
| backend.puris.own.bpns | string | `"BPNS4444444444XX"` | Own BPNS of the EDC |
| backend.puris.own.country | string | `"Germany"` | Own country |
| backend.puris.own.name | string | `"YOUR-COMPANY-NAME"` | Own name (self-description) |
| backend.puris.own.site.name | string | `"YOUR-SITE-NAME"` | Own site name |
| backend.puris.own.streetnumber | string | `"Musterstraße 110A"` | Own street and number |
| backend.puris.own.zipcodeandcity | string | `"12345 Musterhausen"` | Own zipcode and city |
| backend.puris.policyprofile.version | string | `"profile2509"` | The default policy profile to use for policy definitions and contract definitions. If you intend to use an EDC before Tractus-x EDC version 0.11.0 or equivalent this needs to be "profile2405". For newer EDC versions (>=0.11.0) you can choose to use the newest version profile2509 or the legacy version profile2405. |
| backend.puris.productionanonymizedsubmodel.apiassetid | string | `"productionanonymizedsubmodel-api-asset"` | Asset ID for ProductionAnonymizedSubmodel API |
| backend.puris.productionsubmodel.apiassetid | string | `"productionsubmodel-api-asset"` | Asset ID for ProductionSubmodel API |
| backend.puris.purpose.name | string | `"cx.puris.base"` | The name of the purpose to use for submodel contracts |
| backend.puris.purpose.version | string | `"1"` | The version of the purpose to use for submodel contracts. NEEDS TO BE PUT AS "STRING"! |
| backend.puris.singlelevelbomasplannedsubmodel.apiassetid | string | `"singlelevelbomasplannedsubmodel-api-asset"` | Asset ID for SingleLevelBomAsPlannedSubmodel API |
| backend.puris.singlelevelusageasplannedsubmodel.apiassetid | string | `"singlelevelusageasplannedsubmodel-api-asset"` | Asset ID for SingleLevelUsageAsPlannedSubmodel API |
| backend.readinessProbe | object | `{"failureThreshold":1,"initialDelaySeconds":0,"periodSeconds":5,"successThreshold":1,"timeoutSeconds":1}` | Checks if the pod is fully ready to operate |
| backend.readinessProbe.failureThreshold | int | `1` | Number of failures (threshold) for a readiness probe |
| backend.readinessProbe.initialDelaySeconds | int | `0` | Delay in seconds after which an initial readiness probe is checked |
| backend.readinessProbe.periodSeconds | int | `5` | Wait time in seconds between readiness probes |
| backend.readinessProbe.successThreshold | int | `1` | Number of trys until a pod is marked ready |
| backend.readinessProbe.timeoutSeconds | int | `1` | Timeout in seconds of the readiness probe |
| backend.replicaCount | int | `1` | Number of replicas of the Kubernetes deployment |
| backend.resources.limits | object | `{"cpu":"3000m","memory":"2048Mi"}` | Maximum resource limits of CPU und memory |
| backend.resources.requests | object | `{"cpu":"1000m","memory":"2048Mi"}` | Minimum requested resources for CPU und memory |
| backend.securityContext | object | `{"allowPrivilegeEscalation":false,"capabilities":{"add":[],"drop":["ALL"]},"runAsGroup":3000,"runAsNonRoot":true,"runAsUser":8877}` | Security configurations |
| backend.securityContext.allowPrivilegeEscalation | bool | `false` | Get more privileges than the parent process |
| backend.securityContext.capabilities.add | list | `[]` | Specifies which capabilities to add to issue specialized syscalls |
| backend.securityContext.capabilities.drop | list | `["ALL"]` | Specifies which capabilities to drop to reduce syscall attack surface |
| backend.securityContext.runAsGroup | int | `3000` | Configures the group id of a user for a run |
| backend.securityContext.runAsNonRoot | bool | `true` | Configures the non-root privileges for a run |
| backend.securityContext.runAsUser | int | `8877` | Configures the user id for a run |
| backend.service.port | int | `8081` | The port of the service |
| backend.service.type | string | `"ClusterIP"` | Type of the service |
| backend.serviceAccount.annotations | object | `{}` | Annotations to add to the service account |
| backend.serviceAccount.create | bool | `true` | Specifies whether a service account should be created |
| backend.serviceAccount.name | string | `""` | The name of the service account to use. If not set and create is true, a name is generated using the fullname template |
| backend.startupProbe.enabled | bool | `true` |  |
| backend.startupProbe.failureThreshold | int | `5` | Number of failures (threshold) for a readiness probe |
| backend.startupProbe.initialDelaySeconds | int | `120` | Delay in seconds after which an initial readiness probe is checked |
| backend.startupProbe.periodSeconds | int | `30` | Wait time in seconds between readiness probes |
| backend.startupProbe.successThreshold | int | `1` | Number of trys until a pod is marked ready |
| backend.tolerations | list | `[]` | Constrains for tolerations |
| frontend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution | list | `[{"podAffinityTerm":{"labelSelector":{"matchExpressions":[{"key":"app.kubernetes.io/name","operator":"DoesNotExist"}]},"topologyKey":"kubernetes.io/hostname"},"weight":100}]` | Rules for the scheduler to find a pod |
| frontend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.labelSelector.matchExpressions | list | `[{"key":"app.kubernetes.io/name","operator":"DoesNotExist"}]` | Matching Expressions as key and operators for the pod affinity |
| frontend.affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.topologyKey | string | `"kubernetes.io/hostname"` | Topology key of the Kubernetes cluster |
| frontend.autoscaling.enabled | bool | `false` | Enable or disable the autoscaling of pods |
| frontend.autoscaling.maxReplicas | int | `100` | Number of maximum replica pods for autoscaling |
| frontend.autoscaling.minReplicas | int | `1` | Number of minimum replica pods for autoscaling |
| frontend.autoscaling.targetCPUUtilizationPercentage | int | `80` | Value of CPU usage in percentage for autoscaling decisions |
| frontend.env | object | `{}` | Extra environment variables that will be passed onto the frontend deployment pods |
| frontend.image.pullPolicy | string | `"IfNotPresent"` | THe policy for the image pull process |
| frontend.image.repository | string | `"tractusx/app-puris-frontend"` | Repository of the docker image |
| frontend.image.tag | string | `""` | Overrides the image tag whose default is the chart appVersion. |
| frontend.imagePullSecrets | list | `[]` | List of used secrets |
| frontend.ingress.annotations | object | `{}` | Annotations for the Ingress controller |
| frontend.ingress.className | string | `"nginx"` | Class name for the Ingress controller |
| frontend.ingress.enabled | bool | `false` | Enable the Ingress |
| frontend.ingress.hosts | list | `[{"host":"your-frontend-host-address.com","paths":[{"path":"/","pathType":"ImplementationSpecific"}]}]` | Hosts for the Ingress controller |
| frontend.ingress.tls | list | `[]` | TLS certificates for the Ingress controller |
| frontend.livenessProbe | object | `{"failureThreshold":3,"initialDelaySeconds":10,"periodSeconds":10,"successThreshold":1,"timeoutSeconds":1}` | Checks whether a pod is alive or not |
| frontend.livenessProbe.failureThreshold | int | `3` | Number of failures (threshold) for a liveness probe |
| frontend.livenessProbe.initialDelaySeconds | int | `10` | Delay in seconds after which an initial liveness probe is checked |
| frontend.livenessProbe.periodSeconds | int | `10` | Wait time in seconds between liveness probes |
| frontend.livenessProbe.successThreshold | int | `1` | Number of trys until a pod is marked alive |
| frontend.livenessProbe.timeoutSeconds | int | `1` | Timeout in seconds of the liveness probe |
| frontend.nameOverride | string | `""` | Possibility to override the name |
| frontend.nodeSelector | object | `{}` | Constrains for the node selector |
| frontend.podAnnotations | object | `{}` | Annotations added to a running pod |
| frontend.podSecurityContext | object | `{"fsGroup":3000,"runAsGroup":3000,"runAsUser":8877,"seccompProfile":{"type":"RuntimeDefault"}}` | Added security contexts for a pod |
| frontend.podSecurityContext.fsGroup | int | `3000` | The owner for volumes and any files created within volumes will belong to this guid |
| frontend.podSecurityContext.runAsGroup | int | `3000` | Processes within a pod will belong to this guid |
| frontend.podSecurityContext.runAsUser | int | `8877` | Runs all processes within a pod with a special uid |
| frontend.podSecurityContext.seccompProfile.type | string | `"RuntimeDefault"` | Restrict a Container's Syscalls with seccomp |
| frontend.puris.appName | string | `"PURIS"` | The name of the app displayed in the frontend |
| frontend.puris.baseUrl | string | `"your-backend-host-address.com"` | The base URL for the backend base URL without further endpoints. Must contain protocol (http/https). If protocol is missing, it's defaulted based on ingress configuration. |
| frontend.puris.defaultProductionTime | string | `"23:59"` | The default production time for production creation |
| frontend.puris.endpointAggregatedData | string | `"aggregated-data"` | The endpoint for interfacing with aggregated material data |
| frontend.puris.endpointAllMaterials | string | `"materials"` | The endpoint for interfacing with all materials |
| frontend.puris.endpointAllPartners | string | `"partners"` | The endpoint for interfacing with all partners |
| frontend.puris.endpointCustomer | string | `"stockView/customer?ownMaterialNumber="` | The endpoint for the customers who buy a material identified via the own material number for the stock view |
| frontend.puris.endpointDataExchangeApproval | string | `"data-exchange-approval"` | The endpoint for data exchange approvals |
| frontend.puris.endpointDataExchangeRequest | string | `"data-exchange-request"` | The endpoint for data exchange requests |
| frontend.puris.endpointDaysOfSupply | string | `"days-of-supply"` | The endpoint for the days of supply submodel |
| frontend.puris.endpointDelivery | string | `"delivery"` | The endpoint for the delivery submodel |
| frontend.puris.endpointDemand | string | `"demand"` | The endpoint for the demand submodel |
| frontend.puris.endpointDemandAndCapacityNotification | string | `"demand-and-capacity-notification"` | The endpoint for demand and capacity notifications |
| frontend.puris.endpointErpScheduleUpdate | string | `"erp-adapter/trigger"` | The endpoint for scheduling an update of erp data (currently only stock supported) |
| frontend.puris.endpointImportFiles | string | `"files"` | The endpoint for importing excel files |
| frontend.puris.endpointIrsJobs | string | `"irs/jobs"` | The endpoint for getting jobs from the IRS adapter |
| frontend.puris.endpointIrsPartnerGrants | string | `"irs/partner-grants"` | The endpoint for getting partner grants from the IRS adapter |
| frontend.puris.endpointIrsRequests | string | `"irs/requests"` | The endpoint for getting queued requests from the IRS adapter |
| frontend.puris.endpointIrsRootGrants | string | `"irs/root-grants"` | The endpoint for getting root grants from the IRS adapter |
| frontend.puris.endpointMaterialNumbersMapping | string | `"stockView/materialnumbers-mapping?ownMaterialNumber="` | The endpoint for mapping own material numbers to the material numbers used by partners |
| frontend.puris.endpointMaterialPartnerRelations | string | `"materialpartnerrelations"` | The endpoint for interfacing with material partner relations |
| frontend.puris.endpointMaterialRelations | string | `"material-relations"` | The endpoint for interfacing with material relations |
| frontend.puris.endpointMaterialStocks | string | `"stockView/material-stocks"` | The endpoint for material stocks for the stock view |
| frontend.puris.endpointMaterials | string | `"stockView/materials"` | The endpoint for materials for the stock view |
| frontend.puris.endpointPartnerDataUpdateBatch | string | `"batch/partner-data-update"` | The endpoint for interfacing with partner data update batch |
| frontend.puris.endpointPartners | string | `"partners"` | The endpoint for partner information |
| frontend.puris.endpointProductStocks | string | `"stockView/product-stocks"` | The endpoint for product stocks for the stock view |
| frontend.puris.endpointProduction | string | `"production"` | The endpoint for the production submodel |
| frontend.puris.endpointProductionRange | string | `"production/range"` | The endpoint for the production range of the production submodel |
| frontend.puris.endpointProducts | string | `"stockView/products"` | The endpoint for products for the stock view |
| frontend.puris.endpointReportedMaterialStocks | string | `"stockView/reported-material-stocks?ownMaterialNumber="` | The endpoint for the partners' (supplier) material stocks that they potentially will deliver to me |
| frontend.puris.endpointReportedProductStocks | string | `"stockView/reported-product-stocks?ownMaterialNumber="` | The endpoint for the partners' (customer) product stocks that they received from me |
| frontend.puris.endpointSupplier | string | `"stockView/supplier?ownMaterialNumber="` | The endpoint for the suppliers who buy a material identified via the own material number for the stock view |
| frontend.puris.endpointUpdateReportedMaterialStocks | string | `"stockView/update-reported-material-stocks?ownMaterialNumber="` | The endpoint for triggering an update of your material stocks on your partners side |
| frontend.puris.endpointUpdateReportedProductStocks | string | `"stockView/update-reported-product-stocks?ownMaterialNumber="` | The endpoint for triggering an update of your product stocks on your partners side |
| frontend.puris.rateLimiting.burst | int | `30` | Burst rate limiting for nginx. |
| frontend.puris.rateLimiting.limit | string | `"10m"` | Bucket zone limit for rate limiting in nginx. |
| frontend.puris.rateLimiting.rate | string | `"10r/s"` | Allowed rates per second for nginx rate limiting. |
| frontend.readinessProbe | object | `{"failureThreshold":3,"initialDelaySeconds":10,"periodSeconds":10,"successThreshold":1,"timeoutSeconds":1}` | Checks if the pod is fully ready to operate |
| frontend.readinessProbe.failureThreshold | int | `3` | Number of failures (threshold) for a readiness probe |
| frontend.readinessProbe.initialDelaySeconds | int | `10` | Delay in seconds after which an initial readiness probe is checked |
| frontend.readinessProbe.periodSeconds | int | `10` | Wait time in seconds between readiness probes |
| frontend.readinessProbe.successThreshold | int | `1` | Number of trys until a pod is marked ready |
| frontend.readinessProbe.timeoutSeconds | int | `1` | Timeout in seconds of the readiness probe |
| frontend.replicaCount | int | `1` |  |
| frontend.resources.limits | object | `{"cpu":"600m","memory":"128Mi"}` | Maximum resource limits of CPU und memory |
| frontend.resources.requests | object | `{"cpu":"200m","memory":"128Mi"}` | Minimum requested resources for CPU und memory |
| frontend.securityContext | object | `{"allowPrivilegeEscalation":false,"capabilities":{"add":[],"drop":["ALL"]},"runAsGroup":3000,"runAsNonRoot":true,"runAsUser":101}` | Security configurations |
| frontend.securityContext.allowPrivilegeEscalation | bool | `false` | Get more privileges than the parent process |
| frontend.securityContext.capabilities.add | list | `[]` | Specifies which capabilities to add to issue specialized syscalls |
| frontend.securityContext.capabilities.drop | list | `["ALL"]` | Specifies which capabilities to drop to reduce syscall attack surface |
| frontend.securityContext.runAsGroup | int | `3000` | Configures the group id of a user for a run |
| frontend.securityContext.runAsNonRoot | bool | `true` | Configures the non-root privileges for a run |
| frontend.securityContext.runAsUser | int | `101` | Configures the user id for a run |
| frontend.service.port | int | `8080` | The port of the service |
| frontend.service.type | string | `"ClusterIP"` | Type of the service |
| frontend.serviceAccount.annotations | object | `{}` | Annotations to add to the service account |
| frontend.serviceAccount.create | bool | `true` | Specifies whether a service account should be created |
| frontend.serviceAccount.name | string | `""` | The name of the service account to use. If not set and create is true, a name is generated using the fullname template |
| frontend.tolerations | list | `[]` | Constrains for tolerations |
| global.domain.backend.ingress | string | `"your-backend-host-address.com"` |  |
| global.domain.frontend.ingress | string | `"your-frontend-host-address.com"` |  |
| idp.clientId | string | `"appXYZ"` | Name of the client which is used for the application. |
| idp.realm | string | `"Catena-X"` | Name of the Realm of the keycloak instance. |
| idp.redirectUrlFrontend | string | `"your-frontend-host-address.com"` | URL to use as keycloak redirect url. |
| idp.url | string | `"https://idp.com/auth"` | The URL to the IDP that should be used. Must contain protocol (http/https). |
| postgresql.auth.database | string | `"postgres"` | Database name of the root user. Must be different than customUser if provided. |
| postgresql.auth.existingSecret | string | `"secret-puris-postgres-init"` | Secret containing the password. For more information look into 'backend-secrets-postgres.yaml' file. |
| postgresql.auth.password | string | `""` | Password of the root user |
| postgresql.auth.username | string | `"postgres"` | Username of the root user |
| postgresql.customUser.database | string | `"puris"` | Name for the custom database to be created and assigned to the custom user |
| postgresql.customUser.name | string | `"puris"` | Name of the custom user to be created |
| postgresql.customUser.password | string | `""` | Password to be used for the custom user |
| postgresql.enabled | bool | `true` | Enable postgres by default, set to false to use existing postgres. Make sure to set backend.puris.jpa.hibernate.ddl-auto accordingly (by default database is created using hibernate ddl from backend). |
| postgresql.image.registry | string | `"docker.io"` |  |
| postgresql.image.repository | string | `"postgres"` |  |
| postgresql.image.tag | string | `"18.0"` |  |
| postgresql.service | object | `{"port":5432}` | Possibility to override the name  nameOverride: "" |
| postgresql.service.port | int | `5432` | Port of postgres database. |

----------------------------------------------
Autogenerated from chart metadata using [helm-docs v1.14.2](https://github.com/norwoodj/helm-docs/releases/v1.14.2)

## NOTICE

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2024 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/puris
