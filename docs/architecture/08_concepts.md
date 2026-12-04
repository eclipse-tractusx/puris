# Cross-cutting Concepts

## Multi-Partner Information

Within the supply network there may be materials / parts that are produced for multiple partners or customers that
share the same material number.
A partner asking for information may not receive any information that are not meant for him. Therefore the PURIS concept
is, that exchanged information MUST be allocated to a partner to not leak any partner relationships in the vertical
direction.

## Material Numbers

In the backend materials are commonly handled by the own material number. The partner material relationship then brings
the respective material number of a partner leading to the following constellations:

- puris user acts as customer:
  - own material number = material number customer
  - material number partner = material number supplier
- puris user acts as supplier:
  - own material number = material number supplier
  - material number partner = material number customer

Furthermore, as of ItemStockSAMM v2.0.0 the supplier CX ID is the sole identifier for a material of a respective
partner.
This leads to two scenarios, within the shared asset approach:

- when acting as a customer, the supplier's global asset id (Catena-X ID) is leading and taken from the
  PartTypeInformation of the supplier's twin.
- when acting as a supplier, the initially generated global asset id (Catena-X ID) is handed over to the customers.

Within PURIS this results in the following steps:

- when creating a material (independent of the role) a global asset id (Catena-X ID) is defined on the material, which
  is used for the supplier twin.
- when creating a mpr, the global asset id (Catena-X ID), initially left null
  - is usually not set (acting as supplier)
  - is set to the supplier's material's catena-X id (acting as customer)

## Exchanged Information Patterns

The PURIS FOSS stores information within the database. This is done for own information and partner information received via the `Connector`.

Partner information always has the Prefix `Reported*` as it's reported by a partner to us. This is commonly easy to distinguish but for some cases a direction and the naming conventions are not always easy to understand. The following table provides information.

| Information Name             | Received from Partner                       | Description / Understanding                                                                                                                                                                                                                                                                           |
|------------------------------|--------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Production                   | Reported Production                        | As a customer, I received the `ReportedProduction` of my supplier.                                                                                                                                                                                                                                     |
| Demand                       | Reported Demand                           | As a supplier, I received the `ReportedDemand` of my customer.                                                                                                                                                                                                                                         |
| DeliveryInformation           | Reported Delivery Information              | As a supplier or customer, I received the `ReportedDeliveryInformation` from my partner. The direction depends on the `IncoTerms` and partner relationship.                                                                                                                                              |
| Days of Supply               | Reported Customer / Supplier Supply       | I can have a days of supply calculation in both roles (customer, supplier) leading to the respective `CustomerSupply` or `SupplierSupply`.  <br>- If I as a supplier request the days of supply of my customer, I receive inbound material supply as `ReportedCustomerSupply`.  <br>- If I as a customer request the days of supply of my supplier, I receive outbound product supply as `ReportedSupplierSupply`.  |
| Item Stock                   | Reported Material / Product Stock         | As any role, inbound stock is referred to as `MaterialStock` and outbound stock is referred to as `ProductStock`.  <br>- If I as a supplier receive a stock from my customer partner, I consider this a `ReportedProductItemStock` (provided as stock with direction `OUTBOUND`).  <br>- If I as a customer receive a stock from my supplier, I consider this a `ReportedMaterialItemStock` (provided as stock with direction `INBOUND`). |

## Data Sovereignty

Following the standard, the following measures have been taken:

- Access Policies and Access Restrictions
- Contract Policies
- Consumer Side Validation
- Views in Frontend (admin access, see [User Guide](../user/User_Guide.md), not handled in this chapter) to
  overview negotiations and transfers.

### Access Policies and Access Restrictions
Each Contract Offer has the same access policies, except for the assets mentioned in [Contract Policies](#contract-policies)
that are only offered to the own BPNL or to all Catena-X members. When creating a partner, for all potential assets a
contract offer is created using the following constraints:

- Business Partner Number Legal Entity (BPNL)
- Membership Credential

Example Access Policy creation request used:

```json
{
  "@context": [
    "http://www.w3.org/ns/odrl.jsonld",
    {
      "edc": "https://w3id.org/edc/v0.0.1/ns/",
      "cx-policy": "https://w3id.org/catenax/2025/9/policy/"
    }
  ],
  "@type": "PolicyDefinitionRequestDto",
  "@id": "BPNL1234567890ZZ_policy",
  "edc:policy": {
    "@type": "Set",
    "permission": [
      {
        "action": "use",
        "constraint": {
          "@type": "LogicalConstraint",
          "and": [
            {
              "@type": "LogicalConstraint",
              "leftOperand": "BusinessPartnerNumber",
              "operator": "eq",
              "rightOperand": "BPNL1234567890ZZ"
            },
            {
              "@type": "LogicalConstraint",
              "leftOperand": "Membership",
              "operator": "eq",
              "rightOperand": "active"
            }
          ]
        }
      }
    ]
  }
}
```

### Digital Twin Registry Configuration

Additionally, when creating the Digital Twins in the Digital Twin Registry, the `ShellDescriptors` are restricted in access using the [classic Access Control](https://github.com/eclipse-tractusx/sldt-digital-twin-registry/tree/main/docs#classic-implementation) which restricts the `specificAssetIds` based on BPNLs.

PURIS FOSS by default creates the DTR Asset on startup by convention (`id` = `DigitalTwinRegistry@<own bpml>`). When onboarding a partner to PURIS FOSS (creating a partner), PURIS FOSS

- Creates an access policy for the partner (Membership active & BPNL)
- Creates a contract definition using the access policy as access and contract policy.

The application does similarly provide access to submodels but with other policies (see below).

One can steer the application to surpass the asset and contract definition for the DTR in PURIS FOSS via the helm chart parameter `puris.backend.dtr.edc.asset.register` set to `false`. This allows PURIS FOSS to be operated with shared enablement services (see [Admin Guide](../admin/Admin_Guide.md)).

### Contract Policies

Three different policies are used depending on the Asset Type:

- Digital Twin Registry: Use Access Policy also as Contract Policy
- Submodels & Message APIs (Notification, Data Exchange Request): Use Contract Policy as defined below
- IRS Recursive Notification API: Framework Agreement and Usage Purpose `cx.core.industrycore:1`, offered with an access policy that only requires an active membership, so that the IRS of all Catena-X members can send recursive requests. This asset is only registered if the IRS adapter is enabled and `backend.puris.irsadapter.registerasset` is `true`.

The following submodels are (additionally) offered to your own BPNL (self-contract), so that your own applications, e.g. the IRS, can consume them via your EDC: `SingleLevelBomAsPlanned`, `SingleLevelUsageAsPlanned`, the anonymized submodels and PartTypeInformation.

_Note: The submodel `PartTypeInformation` is also registered with the same Contract Policy as the other Submodels._

The Constraints used for the Submodel Contract Policies are the following:

- Framework Agreement credential (partner signed the Framework Agreement)
- Usage Purpose (for what can the data be used)

Example for Submodels based on following configurations:

| Property (helm)                             | Value         |
|---------------------------------------------|---------------|
| backend.puris.frameworkagreement.credential | Puris         |
| backend.puris.frameworkagreement.version    | 1.0           |
| backend.puris.purpose.name                  | cx.puris.base |
| backend.puris.purpose.version               | 1             |

```json
{
  "@context": [
    "http://www.w3.org/ns/odrl.jsonld",
    {
      "edc": "https://w3id.org/edc/v0.0.1/ns/",
      "cx-policy": "https://w3id.org/catenax/2025/9/policy/"
    }
  ],
  "@type": "PolicyDefinitionRequestDto",
  "@id": "Contract_Policy",
  "edc:policy": {
    "@type": "Set",
    "profile": "cx-policy:profile2405",
    "permission": [
      {
        "action": "use",
        "constraint": {
          "@type": "LogicalConstraint",
          "and": [
            {
              "@type": "LogicalConstraint",
              "leftOperand": "https://w3id.org/catenax/2025/9/policy/FrameworkAgreement",
              "operator": "eq",
              "rightOperand": "Puris:1.0"
            },
            {
              "@type": "LogicalConstraint",
              "leftOperand": "https://w3id.org/catenax/2025/9/policy/UsagePurpose",
              "operator": "eq",
              "rightOperand": "cx.puris.base:1"
            }
          ]
        }
      }
    ]
  }
}
```

_Note: see configuration of usage policies in [AdminGuide](../admin/Admin_Guide.md)._

### Consumer Side Validation

Following
the [Digital Twin KIT](https://eclipse-tractusx.github.io/docs-kits/kits/Digital%20Twin%20Kit/Software%20Development%20View/dt-kit-software-development-view#usage-policies)
an empty contract policy shall be used for the DRR. This application does **NOT** check the contract policy of the
Digital Twin Registry, and uses an Access Policy on its own.

For Submodel assets a validation is performed: Whenever the catalog is queried for a Submodel Asset, the returned
catalog is filtered to the same policy that has been configured for the PURIS FOSS.

- if none matches, no negotiation is started
- if at least one matching definition is found, the first is taken to start the negotiation.

The Contract Policy definition can be found above.

## Reusing Contracts & Caching DTR information

Following the Digital Twin KIT, assets in the EDC can be cut as follows:

1. one asset per material and submodel
2. one asset per submodel (implicitly emphasized by standards)
3. one asset per material (excluded by standards)

**NOTE: the PURIS FOSS assumes the second and can only optimize and cache the information for the second case.**

There are two kind of assets, the PURIS FOSS application works with:

- Application Programming Interfaces (currently only the DTR)
- Submodel Endpoints (value-only serialization)

When contracting, the following information (`ContractMapping`) is stored per partner (bpnl):

- asset id
- contract id
- protocol url of edc

When a new transfer is needed, the system checks if a `ContractMapping` for the resource in question exists.

- If yes,
  - use this information to get the data directly via the EDC by initializing a transfer.
  - if anything fails, go the whole way to get the data (contract DTR, contract submodel, save ContractMapping)
- if no,
  - go the whole way to get the data (contract DTR, contract submodel, save ContractMapping)

Sidenote: Edc information and hrefs for submodels are always taken from the `ShellDescriptor`. That means that whenever
a submodel is requested, the DTR of a partner is queried.

Whenever a partner is created, all exchanged information APIs that comply to a Catena-X standard are registered as
contract offer for the partner's BPNL.

## IRS Adapter

A demand and capacity notification may affect a material that is several tiers away in the supply chain. PURIS itself
only exchanges data with direct partners. To get insight into deeper tiers, PURIS can be connected to an external
[Item Relationship Service (IRS)](https://github.com/eclipse-tractusx/item-relationship-service), which recursively
collects anonymized PURIS data along the bill of materials (use case `PURIS_ITEM_STOCK_ANONYMIZED_RECURSIVE`,
life cycle `asPlanned`). The IRS is not part of PURIS. The adapter is optional and disabled by default. For
configuration refer to the [Admin Guide](../admin/Admin_Guide.md#configure-irs-adapter).

### Chain Opening Grants

The IRS only traverses a partner's part of the chain if that partner has opened it for the requester. Such a
permission is called a chain opening grant. It is identified by `requesterBpn`, `globalAssetId` and
`sourceDisruptionId` (the source disruption of the notification), is valid for a time window, and lists the
`allowedBpnls` that may be queried recursively. PURIS derives grants from the data exchange approval flow of
notifications:

| Grant type    | Requester         | Material (`globalAssetId`)                                   | Created when                                                                    |
| ------------- | ----------------- | ------------------------------------------------------------ | ------------------------------------------------------------------------------- |
| Root grant    | own BPNL          | parent material of a material affected by a reported notification | a data exchange approval for an own, non-forwarded request is received           |
| Partner grant | the partner's BPNL | own material directly affected by the own notification        | an own data exchange approval has been sent to the partner                       |

The `allowedBpnls` of a grant are the partners of the reported notifications that back it. For a partner grant, these
are the further upstream partners that approved their part of the same disruption. Before a grant is sent, PURIS checks
that every allowed BPNL is backed by an active notification covering a child material of the grant's material. When
notifications change, are resolved, or new approvals arrive, the affected grants are recalculated and updated, or
deleted when no notification backs them anymore.

The sync status of a grant shows whether the IRS reflects the local state: `NOT_SYNCED` (never reached the IRS),
`PENDING` (a request is queued), `SYNCED`, `OUT_OF_SYNC` (changed locally or last request failed) and `DELETED`.

### Jobs

An IRS job starts the recursive data collection for one product and one source disruption. A job is created
automatically for every root grant of a notification once its data exchange approval is finalized. Admins can also
create one manually in the frontend. A material is only eligible if it is a product and at least one of its child
materials is affected by an active notification. Only one queued job per material and source disruption is allowed.

After the job has been created, PURIS polls its status every `job.polldelayseconds`. Once the job is `COMPLETED`, the
response is mapped to aggregated material data and stored. A new result replaces the previously stored result for the same source disruption and material. For the states `CANCELED` and `ERROR` nothing is stored.

### Request Queue

All calls to the IRS (policy registration, grant creation/update/deletion, job creation and job status polls) are not
sent synchronously, but stored as queued requests and sent by a background worker:

- The worker checks for due requests every `queue.pollintervalseconds`.
- A failed request is retried with exponential backoff until `queue.maxattempts` is reached. Then it is marked
  `FAILED` and the linked grant or job is updated accordingly.
- When a new request is queued for an entity that still has a `PENDING` request, the older one is `CANCELLED`, so that
  at most one request per entity is in flight.
- Admins can retry `FAILED` requests via the frontend, unless a newer request for the same entity is already pending.

Requests that change IRS configuration (policies, grants) are authenticated with the admin secret. Job requests use the
regular secret.

### Frontend

The "IRS Integration" view (`PURIS_ADMIN` only) lists root grants, partner grants, jobs and queued requests. It allows
creating jobs for existing root grants and retrying failed requests. See the [User Guide](../user/User_Guide.md#irs-integration).

### Recursive Notification Asset

To allow the IRS instances of other Catena-X members to send recursive requests to your IRS, PURIS registers an asset
for the IRS recursive notification API at your EDC on startup (`backend.puris.irsadapter.registerasset`, default
`true`). The asset points to your IRS and is offered to all Catena-X members (see [Contract Policies](#contract-policies)).
The corresponding contract policy is also registered in the IRS policy store. Disable the registration if the asset is
already provided by other means, e.g. by another application on a shared EDC.

## Security

Backend APIs are secured by an API Key. The Frontend may be configured to be accessed based on keycloak authentication.
Refer to the [Admin Guide](../admin/Admin_Guide.md) for further information.

Access to respective resources is always granted based on the actual relationships as stated in section 'Multi-Partner
Information'. Means there are two levels of security:

1. The partner is maintained and access has been granted via the EDC.
2. The partner is routed through the EDC.

To do the second, the Connector in use needs the
extension [provision additional headers](https://github.com/eclipse-tractusx/tractusx-edc/tree/main/edc-extensions/provision-additional-headers).

Beside that the Backend can be configured to use the DTR with an IDP. The PURIS application could differentiate two
users. For configuration, please refer to the [Admin Guide](../admin/Admin_Guide.md).

- read access client for the EDC: added to the `dataAddress` of the DTR Asset
- manage access client for the PURIS application: used to create and manage the ShellDescriptors

_Note: The reference
implementation [Digital Twin Registry](https://github.com/eclipse-tractusx/sldt-digital-twin-registry)
currently only works with one client._

## NOTICE

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2024 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/puris
