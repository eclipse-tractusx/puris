/*
 * Copyright (c) 2022 Volkswagen AG
 * Copyright (c) 2022 Fraunhofer-Gesellschaft zur Foerderung der angewandten Forschung e.V. (represented by Fraunhofer ISST)
 * Copyright (c) 2022 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.tractusx.puris.backend.common.edc.logic.service;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.eclipse.tractusx.puris.backend.common.edc.domain.model.AssetType;
import org.eclipse.tractusx.puris.backend.common.edc.domain.model.DspProtocolVersionEnum;
import org.eclipse.tractusx.puris.backend.common.edc.domain.model.JsonLdConstants;
import org.eclipse.tractusx.puris.backend.common.edc.logic.util.EdcRequestBodyBuilder;
import org.eclipse.tractusx.puris.backend.common.edc.logic.util.JsonLdUtils;
import org.eclipse.tractusx.puris.backend.common.util.PatternStore;
import org.eclipse.tractusx.puris.backend.common.util.VariablesService;
import org.eclipse.tractusx.puris.backend.irs.IrsAdapterConfiguration;
import org.eclipse.tractusx.puris.backend.irs.logic.service.IrsPolicyStoreService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.common.domain.model.DirectionEnum;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.PolicyProfileVersionEnumeration;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.FunctionEnum;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v2.PartSitesInformationAsPlanned;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service Layer of EDC Adapter. Builds and sends requests to a productEDC.
 * The EDC connection is configured using the application.properties file.
 */
@Service
@Slf4j
public class EdcAdapterService {
    private static final OkHttpClient CLIENT = new OkHttpClient();
    private final Map<DspaceVersionCacheKey, DspaceVersionParams> dspaceVersionParamsCache = new ConcurrentHashMap<>();
    @Autowired
    private VariablesService variablesService;
    private final ObjectMapper objectMapper;
    @Autowired
    private EdcRequestBodyBuilder edcRequestBodyBuilder;

    @Autowired
    private EdcContractMappingService edcContractMappingService;

    @Autowired
    private JsonLdUtils jsonLdUtils;

    @Autowired
    private IrsPolicyStoreService irsPolicyStoreService;

    @Autowired
    private IrsAdapterConfiguration irsAdapterConfiguration;

    private final Pattern urlPattern = PatternStore.URL_PATTERN;

    public EdcAdapterService(
        ObjectMapper objectMapper,
        VariablesService variablesService,
        EdcRequestBodyBuilder edcRequestBodyBuilder,
        EdcContractMappingService edcContractMappingService,
        JsonLdUtils jsonLdUtils
    ) {
        this.objectMapper = objectMapper;
        this.variablesService = variablesService;
        this.edcRequestBodyBuilder = edcRequestBodyBuilder;
        this.edcContractMappingService = edcContractMappingService;
        this.jsonLdUtils = jsonLdUtils;
    }

    /**
     * Util method for issuing a GET request to the management api of your control plane.
     * Any caller of this method has the responsibility to close
     * the returned Response object after using it.
     *
     * @param pathSegments The path segments
     * @param queryParams  The query parameters to use
     * @return The response
     * @throws IOException If the connection to your control plane fails
     */
    public Response sendGetRequest(List<String> pathSegments, Map<String, String> queryParams) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(variablesService.getEdcManagementUrl()).newBuilder();
        for (var pathSegment : pathSegments) {
            urlBuilder.addPathSegment(pathSegment);
        }
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
        }
        var request = new Request.Builder()
            .get()
            .url(urlBuilder.build())
            .header("X-Api-Key", variablesService.getEdcApiKey())
            .build();
        return CLIENT.newCall(request).execute();
    }

    /**
     * Util method for issuing a GET request to the management api of your control plane.
     * Any caller of this method has the responsibility to close
     * the returned Response object after using it.
     *
     * @param pathSegments The path segments
     * @return The response
     * @throws IOException If the connection to your control plane fails
     */
    public Response sendGetRequest(List<String> pathSegments) throws IOException {
        return sendGetRequest(pathSegments, new HashMap<>());
    }

    /**
     * Util method for issuing a POST request to the management api of your control plane.
     * Any caller of this method has the responsibility to close
     * the returned Response object after using it.
     *
     * @param requestBody  The request body, not null
     * @param pathSegments The path segments
     * @return The response from your control plane
     * @throws IOException If the connection to your control plane fails
     */
    public Response sendPostRequest(JsonNode requestBody, List<String> pathSegments) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(variablesService.getEdcManagementUrl()).newBuilder();
        for (var pathSegment : pathSegments) {
            urlBuilder.addPathSegment(pathSegment);
        }
        RequestBody body = RequestBody.create(requestBody.toString(), MediaType.parse("application/json"));

        var request = new Request.Builder()
            .post(body)
            .url(urlBuilder.build())
            .header("X-Api-Key", variablesService.getEdcApiKey())
            .header("Content-Type", "application/json")
            .build();

        return CLIENT.newCall(request).execute();
    }

    /**
     * Call this method at startup to register the necessary request and
     * response apis. In case you are using the framework agreement feature,
     * the framework agreement policy will be registered as well here.
     *
     * @return true if all registrations were successful, otherwise false
     */
    public boolean registerAssetsInitially() {
        boolean result;
        log.info("Registration of PURIS contract policy for profile 24.05 successful {}", (result = createPurisContractPolicy(PolicyProfileVersionEnumeration.POLICY_PROFILE_2405)));
        if (variablesService.getEdcProfileVersion() == PolicyProfileVersionEnumeration.POLICY_PROFILE_2509) {
            log.info("Registration of PURIS contract policy for profile 25.09 successful {}", (result = createPurisContractPolicy(PolicyProfileVersionEnumeration.POLICY_PROFILE_2509)));
        }
        boolean assetRegistration;

        // In future one may detect DTR Asset
        // Two Scenarios:
        // 1. Migrate from old version => migrate assets
        // 2. Detect other definition => if we understand them, migrate our assets if needed
        // - Terminate Contract Definition
        // - Detect Contract Definition
        // - Migrate old Contract Definition
        if (variablesService.isRegisterDtrAssetFlag()){
            // Consider to  instead identify the the DTR Asset and Contract Definitions manually. Then consider the following:
            // DTR asset needs same oauth2 config (except clientSecretKey), url), dct:type, cx-common:version
            // Contract und Access Policy as expected
            log.info("Registration of DTR Asset successful {}", (assetRegistration = registerDtrAsset()));
            result &= assetRegistration;
            log.info("Registration of DTR contract policy for profile 24.05 successful {}", (result &= createDtrContractPolicy(PolicyProfileVersionEnumeration.POLICY_PROFILE_2405)));
            if (variablesService.getEdcProfileVersion() == PolicyProfileVersionEnumeration.POLICY_PROFILE_2509) {
                log.info("Registration of DTR contract policy for profile 25.09 successful {}", (result &= createDtrContractPolicy(PolicyProfileVersionEnumeration.POLICY_PROFILE_2509)));
            }
        }else {
            log.info("Registration of DTR Asset has been disabled. The application does not create the DTR Asset and Contract Definitions.");
        }
        log.info("Registration of ItemStock 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getItemStockSubmodelApiAssetId(),
            variablesService.getItemStockSubmodelEndpoint(),
            AssetType.ITEM_STOCK_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Planned Production 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getProductionSubmodelApiAssetId(),
            variablesService.getProductionSubmodelEndpoint(),
            AssetType.PRODUCTION_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Short Term Material Demand 1.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getDemandSubmodelApiAssetId(),
            variablesService.getDemandSubmodelEndpoint(),
            AssetType.DEMAND_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Delivery Information 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getDeliverySubmodelApiAssetId(),
            variablesService.getDeliverySubmodelEndpoint(),
            AssetType.DELIVERY_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Demand and Capacity Notification 2.0.0 asset successful {}", (assetRegistration = registerNotificationAsset(
            variablesService.getNotificationApiAssetId(),
            variablesService.getNotificationEndpoint()
        )));
        result &= assetRegistration;
        log.info("Registration of Days of Supply 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getDaysOfSupplySubmodelApiAssetId(),
            variablesService.getDaysOfSupplySubmodelEndpoint(),
            AssetType.DAYS_OF_SUPPLY.URN_SEMANTIC_ID
        )));
        log.info("Registration of DataExchangeRequest 1.0.0 asset successful {}", (assetRegistration = registerDigitalTwinEventApiAsset(
            variablesService.getDigitalTwinEventApiAssetId(),
            variablesService.getDigitalTwinEventApiEndpoint()
        )));
        result &= assetRegistration;
        log.info("Registration of DigitalTwinEvent API 3.0.0 asset successful {}", (assetRegistration = registerDataExchangeRequestAsset(
            variablesService.getDataExchangeRequestApiAssetId(),
            variablesService.getDataExchangeRequestEndpoint()
        )));
        result &= assetRegistration;
        log.info("Registration of Anonymized Item Stock Information 1.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getItemStockAnonymizedSubmodelApiAssetId(),
            variablesService.getItemStockAnonymizedSubmodelEndpoint(),
            AssetType.ITEM_STOCK_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Anonymized Delivery Information 1.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getDeliveryAnonymizedSubmodelApiAssetId(),
            variablesService.getDeliveryAnonymizedSubmodelEndpoint(),
            AssetType.DELIVERY_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Anonymized Planned Production 1.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getProductionAnonymizedSubmodelApiAssetId(),
            variablesService.getProductionAnonymizedSubmodelEndpoint(),
            AssetType.PRODUCTION_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Single Level Bom As Planned 3.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getSingleLevelBomAsPlannedSubmodelApiAssetId(),
            variablesService.getSingleLevelBomAsPlannedSubmodelEndpoint(),
            AssetType.SINGLE_LEVEL_BOM_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of Single Level Usage As Planned 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getSingleLevelUsageAsPlannedSubmodelApiAssetId(),
            variablesService.getSingleLevelUsageAsPlannedSubmodelEndpoint(),
            AssetType.SINGLE_LEVEL_USAGE_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of PartTypeInformationLegacy 1.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getPartTypeLegacySubmodelApiAssetId(),
            variablesService.getParttypeInformationLegacyServerendpoint(),
            AssetType.PART_TYPE_INFORMATION_LEGACY_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        log.info("Registration of PartTypeInformation 2.0.0 submodel successful {}", (assetRegistration = registerSubmodelAsset(
            variablesService.getPartTypeSubmodelApiAssetId(),
            variablesService.getParttypeInformationServerendpoint(),
            AssetType.PART_TYPE_INFORMATION_SUBMODEL.URN_SEMANTIC_ID
        )));
        result &= assetRegistration;
        if (irsAdapterConfiguration.isIrsAdapterEnabled() && irsAdapterConfiguration.isIrsAdapterRegisterAsset()) {
            log.info("Registration of IRS recursive notification asset and contract successful {}", (assetRegistration = registerRecursiveIrsNotificationAssetAndContract()));
            result &= assetRegistration;
        } else {
            log.info("Registration of IRS recursive notification asset is disabled (IRS adapter enabled: {}, register asset: {}).",
                irsAdapterConfiguration.isIrsAdapterEnabled(), irsAdapterConfiguration.isIrsAdapterRegisterAsset());
        }
        log.info("Registration of self-contracts successful {}", (assetRegistration = createPolicyAndContractDefForOwnPartner()));
        result &= assetRegistration;
        return result;
    }

    /**
     * Utility method to register policy- and contract-definitions for both the
     * REQUEST and the RESPONSE-Api specifically for the given partner.
     *
     * @param partner The partner
     * @return true, if all registrations ran successfully
     */
    public boolean createPolicyAndContractDefForPartner(Partner partner) {
        boolean result = createBpnlAndMembershipPolicyDefinitionForPartner(partner);
        if (variablesService.isRegisterDtrAssetFlag()){
            // To consider: Asset migration -> Create a MembershipPolicyDefitionForPartner only
            result &= createDtrContractDefinitionForPartner(partner);
        }
        result &= createContractDefinitionForPartner(variablesService.getItemStockSubmodelApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getProductionSubmodelApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getDemandSubmodelApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getDeliverySubmodelApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getNotificationApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getDataExchangeRequestApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getDaysOfSupplySubmodelApiAssetId(), partner);
        result &= createContractDefinitionForPartner(variablesService.getDigitalTwinEventApiAssetId(), partner);
        createContractDefinitionForPartner(variablesService.getPartTypeSubmodelApiAssetId(), partner);
        return createContractDefinitionForPartner(variablesService.getPartTypeLegacySubmodelApiAssetId(), partner) && result;
    }

    /**
     * Register contract definitions for assets that should only be accessible by the own organization.
     * Creates access policy restricted to own BPNL (with membership credential requirement).
     * Contract policy uses standard Framework Agreement terms.
     *
     * Registers self-contract definitions for every supported {@link PolicyProfileVersionEnumeration}.
     * Profile 2405 is always supported for compatibility. Profile 2509 is only added if the
     * app's configured profile is 2509, since not every partner's EDC can negotiate that profile.
     *
     * The access policy itself is not profile-specific (it is always built for the app's
     * configured profile, see {@link EdcRequestBodyBuilder#buildBpnAndMembershipRestrictedPolicy}),
     * so it only needs to be registered once, outside the loop, and shared by every profile's
     * contract definitions.
     *
     * @return true if all registrations were successful, otherwise false
     */
    private boolean createPolicyAndContractDefForOwnPartner() {
        Partner ownPartner = new Partner();
        ownPartner.setBpnl(variablesService.getOwnBpnl());

        boolean result = createBpnlAndMembershipPolicyDefinitionForPartner(ownPartner);
        log.info("Self policy definition registration {}", result ? "successful" : "failed");

        for (PolicyProfileVersionEnumeration profileVersion : EnumSet.of(PolicyProfileVersionEnumeration.POLICY_PROFILE_2405, variablesService.getEdcProfileVersion())) {
            ownPartner.setPolicyProfileVersion(profileVersion);

            result &= createSelfContractDefinition("SingleLevelBomAsPlanned",
                variablesService.getSingleLevelBomAsPlannedSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("SingleLevelUsageAsPlanned",
                variablesService.getSingleLevelUsageAsPlannedSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("ItemStockAnonymized",
                variablesService.getItemStockAnonymizedSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("DeliveryInformationAnonymized",
                variablesService.getDeliveryAnonymizedSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("PlannedProductionOutputAnonymized",
                variablesService.getProductionAnonymizedSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("PartTypeInformation",
                variablesService.getPartTypeSubmodelApiAssetId(), ownPartner);
            result &= createSelfContractDefinition("PartTypeInformationLegacy",
                variablesService.getPartTypeLegacySubmodelApiAssetId(), ownPartner);
        }

        return result;
    }

    private boolean createSelfContractDefinition(String logName, String assetId, Partner ownPartner) {
        boolean contractReg = createContractDefinitionForPartner(assetId, ownPartner);
        log.info("Self-contract for {} (profile {}) {}", logName, ownPartner.getPolicyProfileVersion().getValue(), contractReg ? "successful" : "failed");
        return contractReg;
    }

    private boolean createContractDefinitionForPartner(String assetId, Partner partner) {
        var body = edcRequestBodyBuilder.buildContractDefinitionWithBpnRestrictedPolicy(assetId, partner);
        try (var response = sendPostRequest(body, List.of("v3", "contractdefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409) {
                    log.info("Contract definition already exists for partner {} and asset {}", partner.getBpnl(), assetId);
                    return true;
                }
                log.warn("Contract definition registration failed for partner {} and asset {}", partner.getBpnl(), assetId);
                if (response.body() != null) {
                    log.warn("Response: \n" + response.body().string());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Contract definition registration failed for partner {} and asset {}", partner.getBpnl(), assetId, e);
            return false;
        }
    }

    private boolean createDtrContractDefinitionForPartner(Partner partner) {
        var body = edcRequestBodyBuilder.buildDtrContractDefinitionForPartner(partner);
        try (var response = sendPostRequest(body, List.of("v3", "contractdefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409) {
                    log.info("Contract definition already exists for partner " + partner.getBpnl() + " and DTR");
                    return true;
                }
                log.warn("Contract definition registration failed for partner " + partner.getBpnl() + " and DTR");
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Contract definition registration failed for partner " + partner.getBpnl() + " and DTR", e);
            return false;
        }
    }

    /**
     * Registers a policy definition that evaluates to true in case all the following conditions apply:
     * 1. The BPNL of the requesting connector is equal to the BPNL of the partner
     * 2. There's a CX membership credential present
     *
     * @param partner The partner to create the policy for
     * @return true, if registration ran successfully
     */
    private boolean createBpnlAndMembershipPolicyDefinitionForPartner(Partner partner) {
        var body = edcRequestBodyBuilder.buildBpnAndMembershipRestrictedPolicy(partner);
        try (var response = sendPostRequest(body, List.of("v3", "policydefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409 || isPolicyExisting(edcRequestBodyBuilder.getBpnPolicyId(partner))) {
                    log.info("Policy definition already exists for partner " + partner.getBpnl());
                    return true;
                }
                log.warn("Policy Registration failed");
                if (response.body() != null) {
                    log.warn("Response: \n" + response.body().string());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register bpnl and membership policy definition for partner " + partner.getBpnl(), e);
            return false;
        }
    }

    private boolean registerMembershipOnlyPolicyDefinition() {
        JsonNode body = edcRequestBodyBuilder.buildMembershipPolicy();
        String policyId = body.get("@id").asText();
        try (var response = sendPostRequest(body, List.of("v3", "policydefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409 || isPolicyExisting(policyId)) {
                    log.info("Policy definition {} already existed", policyId);
                    return true;
                }
                log.warn("Policy definition registration failed for {}", policyId);
                if (response.body() != null) {
                    log.warn("Response: \n{}", response.body().string());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register policy definition {}", policyId, e);
            return false;
        }
    }

    /**
     * Registers the framework agreement policy definition
     *
     * @return true, if registration ran successfully
     */
    private boolean createPurisContractPolicy(PolicyProfileVersionEnumeration profileVersion) {
        var body = edcRequestBodyBuilder.buildPurisFrameworkPolicy(profileVersion);
        try (var response = sendPostRequest(body, List.of("v3", "policydefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409 || isPolicyExisting(profileVersion.CONTRACT_POLICY_ID)) {
                        log.info("PURIS Framework agreement policy definition already existed");
                } else {
                    log.warn("Framework Policy Registration failed");
                    if (response.body() != null) {
                        log.warn("Response: \n" + response.body().string());
                    }
                    return false;
                }
            }
            /** 
             * if the IRS adapter is enabled the framework policy for 24.05 should be registered in the policy store
             * currently policies for 25.09 are not supported in the IRS.
             */
            if (profileVersion == PolicyProfileVersionEnumeration.POLICY_PROFILE_2405) {
                irsPolicyStoreService.createPurisFrameworkPolicy();
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register Framework Policy", e);
            return false;
        }
    }

    /**
     * Registers the framework agreement policy definition
     *
     * @return true, if registration ran successfully
     */
    private boolean createDtrContractPolicy(PolicyProfileVersionEnumeration profileVersion) {
        var body = edcRequestBodyBuilder.buildDtrFrameworkPolicy(profileVersion);
        try (var response = sendPostRequest(body, List.of("v3", "policydefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409 || isPolicyExisting(profileVersion.DTR_CONTRACT_POLICY_ID)) {
                        log.info("DTR Framework agreement policy definition already existed");
                } else {
                    log.warn("DTR Framework Policy Registration failed");
                    if (response.body() != null) {
                        log.warn("Response: \n" + response.body().string());
                    }
                    return false;
                }
            }
            /** 
             * if the IRS adapter is enabled the DTR framework policy for 24.05 should be registered in the policy store
             * currently policies for 25.09 are not supported in the IRS.
             */
            if (profileVersion == PolicyProfileVersionEnumeration.POLICY_PROFILE_2405) {
                irsPolicyStoreService.createDtrFrameworkPolicy();
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register Framework Policy", e);
            return false;
        }
    }

    private boolean registerDtrAsset() {
        var body = edcRequestBodyBuilder.buildDtrRegistrationBody();
        return sendAssetRegistrationRequest(body, "DTR");
    }

    private boolean registerSubmodelAsset(String assetId, String endpoint, String semanticId) {
        var body = edcRequestBodyBuilder.buildSubmodelRegistrationBody(assetId, endpoint, semanticId);
        return sendAssetRegistrationRequest(body, assetId);
    }

    private boolean registerNotificationAsset(String assetId, String endpoint) {
        var body = edcRequestBodyBuilder.buildNotificationRegistrationBody(assetId, endpoint);
        return sendAssetRegistrationRequest(body, assetId);
    }

    private boolean registerDataExchangeRequestAsset(String assetId, String endpoint) {
        var body = edcRequestBodyBuilder.buildDataExchangeRequestRegistrationBody(assetId, endpoint);
        return sendAssetRegistrationRequest(body, assetId);
    }

    private boolean registerDigitalTwinEventApiAsset(String assetId, String endpoint) {
        var body = edcRequestBodyBuilder.buildDigitalTwinEventApiRegistrationBody(assetId, endpoint);
        return sendAssetRegistrationRequest(body, assetId);
    }

    /**
     * Registers the asset of the IRS recursive notification API together with a membership-only access policy,
     * the IRS recursive contract policy and the contract definition linking them. This way, the IRS instances of
     * Already existing registrations (409) count as success, so the registration may be repeated on every start.
     *
     * @return true, if all registrations were successful
     */
    private boolean registerRecursiveIrsNotificationAssetAndContract() {
        boolean result = registerRecursiveIrsNotificationAsset();
        result &= registerMembershipOnlyPolicyDefinition();
        result &= createRecursiveIrsNotificationContractPolicy();
        result &= createRecursiveIrsNotificationContractDefinition();
        return result;
    }

    private boolean registerRecursiveIrsNotificationAsset() {
        JsonNode body;
        try {
            body = edcRequestBodyBuilder.buildRecursiveIrsNotificationRegistrationBody();
        } catch (Exception e) {
            log.error("Failed to build the IRS recursive notification asset", e);
            return false;
        }
        return sendAssetRegistrationRequest(body, variablesService.getIrsRecursiveNotificationApiAssetId());
    }

    /**
     * Registers the contract policy of the IRS recursive notification asset. Once the policy definition exists
     * in the EDC, the same policy is enqueued for the IRS policy store, so that the own IRS accepts it when
     * contracting the IRS recursive notification assets of partners.
     *
     * @return true, if the policy definition was registered (or already existed) and the IRS policy was enqueued
     */
    private boolean createRecursiveIrsNotificationContractPolicy() {
        JsonNode body = edcRequestBodyBuilder.buildRecursiveIrsNotificationContractPolicy();
        String policyId = body.get("@id").asText();
        try (var response = sendPostRequest(body, List.of("v3", "policydefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409 || isPolicyExisting(policyId)) {
                    log.info("IRS recursive notification contract policy definition {} already existed", policyId);
                } else {
                    log.warn("IRS recursive notification contract policy registration failed for {}", policyId);
                    if (response.body() != null) {
                        log.warn("Response: \n{}", response.body().string());
                    }
                    return false;
                }
            }
            irsPolicyStoreService.createIrsFrameworkPolicy();
            return true;
        } catch (Exception e) {
            log.error("Failed to register IRS recursive notification contract policy {}", policyId, e);
            return false;
        }
    }

    private boolean createRecursiveIrsNotificationContractDefinition() {
        var body = edcRequestBodyBuilder.buildRecursiveIrsNotificationContractDefinition();
        try (var response = sendPostRequest(body, List.of("v3", "contractdefinitions"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409) {
                    log.info("IRS recursive notification contract definition already existed");
                    return true;
                }
                log.warn("IRS recursive notification contract definition registration failed");
                if (response.body() != null) {
                    log.warn("Response: \n{}", response.body().string());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register IRS recursive notification contract definition", e);
            return false;
        }
    }

    private boolean sendAssetRegistrationRequest(JsonNode body, String assetId) {
        try (var response = sendPostRequest(body, List.of("v3", "assets"))) {
            if (!response.isSuccessful()) {
                if (response.code() == 409) {
                    log.info("Asset {} already existed", assetId);
                    return true;
                }
                log.warn("Asset registration failed for {}", assetId);
                if (response.body() != null) {
                    log.warn("Response: \n" + response.body().string());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("Failed to register {} Asset", assetId, e);
            return false;
        }
    }

    /**
     * Retrieve the response to an unfiltered catalog request from the partner
     * using the resolved DSP version parameters.
     *
     * @param dspaceVersionParams Resolved DSP endpoint, connector id and protocol version of your partner
     * @param filter              Map of key (leftOperand) and values (rightOperand) to use as filterExpression with equal operand
     * @return The response containing the full catalog, if successful
     */
    public Response getCatalogResponse(DspaceVersionParams dspaceVersionParams, Map<String, String> filter) throws IOException {
        return sendPostRequest(edcRequestBodyBuilder.buildBasicCatalogRequestBody(dspaceVersionParams, filter), List.of("v3", "catalog", "request"));
    }

    /**
     * Retrieve an (unfiltered) catalog from the partner with the
     * resolved DSP version parameters.
     *
     * @param dspaceVersionParams Resolved DSP endpoint, connector id and protocol version of your partner
     * @param filter              Map of key (leftOperand) and values (rightOperand) to use as filterExpression with equal operand
     * @return The full catalog
     * @throws IOException If the connection to the partners control plane fails
     */
    public JsonNode getCatalog(DspaceVersionParams dspaceVersionParams, Map<String, String> filter) throws IOException {
        try (var response = getCatalogResponse(dspaceVersionParams, filter)) {
            JsonNode responseNode = objectMapper.readTree(response.body().string());
            log.debug("Got Catalog response {}", responseNode.toPrettyString());
            return responseNode;
        }

    }

    /**
     * represents the latest version information from dspaceVersionParams endpoint
     *
     * @param counterPartyId      The counterPartyId taken from endpoint
     * @param counterPartyAddress The dsp url taken from endpoint for the given protocol
     * @param protocol            The protocol version used
     * @return a newly initialized DspaceVersionParams
     */
    public record DspaceVersionParams (String counterPartyId, String counterPartyAddress, DspProtocolVersionEnum protocol) {}

    private record DspaceVersionCacheKey(String partnerBpnl, String dspUrl) {}

    /**
     * represents the latest version information from dspaceVersionParams endpoint
     *
     * @param partnerBpnl The bpnl of your partner used for identification and lookup of did 
     * @param dspUrl      The dsp url known from your partner (master data / discovery)
     * @return the cached or freshly resolved {@link DspaceVersionParams} of your partner, or a fallback prior to TX Connector 0.10.0
     */
    public DspaceVersionParams getPartnerDspaceVersionParams(String partnerBpnl, String dspUrl) throws IOException{
        DspaceVersionCacheKey cacheKey = new DspaceVersionCacheKey(partnerBpnl, dspUrl);
        DspaceVersionParams cachedParams = dspaceVersionParamsCache.get(cacheKey);
        if (cachedParams != null) {
            log.debug("Using cached Dspace Version Params for partner {} and dspUrl {}", partnerBpnl, dspUrl);
            return cachedParams;
        }

        JsonNode dspaceVersionParamsRequest = edcRequestBodyBuilder.buildDspaceVersionParamsRequest(dspUrl, partnerBpnl);
        final DspaceVersionParams fallback = new DspaceVersionParams(partnerBpnl, dspUrl, DspProtocolVersionEnum.V_0_8);
        try (Response response = this.sendPostRequest(dspaceVersionParamsRequest, List.of("v4alpha", "connectordiscovery", "dspversionparams"))) {
            DspaceVersionParams dspaceVersionParams = null;
            // if connector version < 0.10.x 404 is returned, then assemble default from dsp v0.8
            if (response.code() == 404)
            {
                // Note: following swagger-ui counterPartyId should be a did - likely this is an upstream example bug
                log.debug("Connector does not yet support endpoint /v4alpha/connectordiscovery/dspversionparams. Fallback to following parameters: {}", fallback.toString());
                dspaceVersionParamsCache.put(cacheKey, fallback);
                return fallback;
            } else if (!response.isSuccessful()){
                log.warn("Dspace version could not be determined and error was not expected. Status code {}; error: {}", response.code(), response.body());
                log.debug("No supported version found, fallback: {}", fallback.toString());
                return fallback;
            }
            JsonNode responseNode = objectMapper.readTree(response.body().string());
            responseNode = jsonLdUtils.expand(responseNode, variablesService.getEdcProfileVersion());
                
            log.debug("Got response from Dspace Version Params request: {}", responseNode.toPrettyString());

            ArrayNode responseArray = null;
            // ensure it's an array
            if (responseNode.isObject()){
                responseArray = objectMapper.createArrayNode().add(responseNode);
            } else {
                responseArray = (ArrayNode) responseNode;
            }

            // collect supported dspace versions
            List<DspaceVersionParams> partnerSupportedDspaceVersions = new ArrayList<>();
            for (JsonNode entry: responseArray){
                // fallback to v.0.8 in case of missing information / issues
                String counterPartyAddress = entry.get(JsonLdConstants.EDC_NAMESPACE + "counterPartyAddress")
                    .get(0)
                    .get("@value")
                    .asText(dspUrl);
                String counterPartyId = entry.get(JsonLdConstants.EDC_NAMESPACE + "counterPartyId")
                    .get(0)
                    .get("@value")
                    .asText(partnerBpnl);
                String protocolString = entry.get(JsonLdConstants.EDC_NAMESPACE + "protocol")
                    .get(0)
                    .get("@value")
                    .asText(DspProtocolVersionEnum.V_0_8.getVersion());
                DspProtocolVersionEnum dspProtocolVersion = DspProtocolVersionEnum.fromVersion(protocolString);
                dspaceVersionParams = new DspaceVersionParams(counterPartyId, counterPartyAddress, dspProtocolVersion);
                log.debug("Partner supports the following dsp version: {}", dspaceVersionParams.toString());
                partnerSupportedDspaceVersions.add(dspaceVersionParams);
            }

            // Identify the highest enum in the list of supported versions based on natural order (youngest -> latest)
            Optional<DspaceVersionParams> latest = partnerSupportedDspaceVersions.stream()
                .max(Comparator.comparingInt(p -> p.protocol().ordinal()));

            // If found any is given / latest found return it or use fallback
            if (latest.isPresent()) {
                log.debug("Will use the following dsp version information for partner: {}", latest.get().toString());
                dspaceVersionParamsCache.put(cacheKey, latest.get());
                return latest.get();
            } else {
                log.debug("No supported version found, fallback: {}", fallback.toString());
                return fallback;
            }
        }
    }

    /**
     * Helper method for contracting a certain asset as specified in the catalog item from
     * a specific Partner.
     *
     * @param assetId             The id of the target asset, as stated by the provider's catalog
     * @param policy              The offer to negotiate, expanded
     * @param dspaceVersionParams Resolved DSP endpoint, connector id and protocol version of the counterparty
     * @return The JSON response to your contract offer.
     * @throws IOException If the connection to the partners control plane fails
     */
    private JsonNode initiateNegotiation(String assetId, JsonNode policy, DspaceVersionParams dspaceVersionParams) throws IOException {
        var requestBody = edcRequestBodyBuilder.buildAssetNegotiationBody(assetId, policy, dspaceVersionParams);
        try (Response response = sendPostRequest(requestBody, List.of("v3", "contractnegotiations"))) {
            JsonNode responseNode = objectMapper.readTree(response.body().string());
            log.debug("Result from negotiation {}", responseNode.toPrettyString());
            return responseNode;
        }
    }

    /**
     * Helper method for contracting a certain asset as specified in the catalog item from
     * a specific Partner.
     * <p>
     * Uses the dspUrl of the partner.
     *
     * @param partner The Partner to negotiate with
     * @param assetId The id of the target asset, as stated by the partner's catalog
     * @param policy  The offer to negotiate, expanded
     * @return The JSON response to your contract offer.
     * @throws IOException If the connection to the partners control plane fails
     */
    private JsonNode initiateNegotiation(Partner partner, String assetId, JsonNode policy) throws IOException {
        DspaceVersionParams dspaceVersionParams = getPartnerDspaceVersionParams(partner.getBpnl(), partner.getEdcUrl());
        return initiateNegotiation(assetId, policy, dspaceVersionParams);
    }

    /**
     * The usage purposes we accept in a contract offer for our own submodel and api assets.
     */
    private List<String> purisAcceptedPurposes() {
        return List.of(variablesService.getPurisPurposeWithVersion());
    }

    /**
     * The usage purposes we accept in a contract offer for a partner's DTR.
     */
    private List<String> dtrAcceptedPurposes() {
        return List.of(JsonLdConstants.DTR_USAGE_PURPOSE, variablesService.getPurisPurposeWithVersion());
    }

    /**
     * Sends a request to the own control plane in order to receive
     * the current status of the previously initiated contractNegotiations as
     * specified by the parameter.
     *
     * @param negotiationId The id of the ongoing negotiation
     * @return The response body
     * @throws IOException If the connection to your control plane fails
     */
    public JsonNode getNegotiationState(String negotiationId) throws IOException {
        try (var response = sendGetRequest(List.of("v3", "contractnegotiations", negotiationId))) {
            String stringData = response.body().string();
            return objectMapper.readTree(stringData);
        }
    }

    /**
     * Sends a request to the own control plane in order to receive
     * a list of all negotiations.
     *
     * @return The response body as String
     * @throws IOException If the connection to your control plane fails
     */
    public Response getAllNegotiations() throws IOException {
        var requestBody = edcRequestBodyBuilder.buildNegotiationsRequestBody();
        return sendPostRequest(requestBody, List.of("v3", "contractnegotiations", "request"));
    }

    /**
     * Sends a request to the own control plane in order to initiate a transfer of
     * a previously negotiated asset.
     *
     * @param partner       The partner
     * @param contractId    The contract id
     * @param partnerEdcUrl The DSP URL to use for this transfer
     * @return The response object
     * @throws IOException If the connection to your control plane fails
     */
    public JsonNode initiateProxyPullTransfer(Partner partner, String contractId, String partnerEdcUrl) throws IOException {
        DspaceVersionParams dspaceVersionParams = getPartnerDspaceVersionParams(partner.getBpnl(), partnerEdcUrl);
        var body = edcRequestBodyBuilder.buildProxyPullRequestBody(contractId, dspaceVersionParams);
        try (var response = sendPostRequest(body, List.of("v3", "transferprocesses"))) {
            String data = response.body().string();
            JsonNode result = objectMapper.readTree(data);
            log.debug("Got response from Proxy pull transfer init: {}", result.toPrettyString());
            return result;
        }
    }

    public JsonNode initiateProxyPullTransfer(Partner partner, String contractId) throws IOException {
        return initiateProxyPullTransfer(partner, contractId, partner.getEdcUrl());
    }

    /**
     * Sends a request to the own control plane in order to receive
     * the current status of the previously initiated transfer as specified by
     * the parameter.
     *
     * @param transferId The id of the transfer in question
     * @return The response from your Controlplane
     * @throws IOException If the connection to your control plane fails
     */
    public JsonNode getTransferState(String transferId) throws IOException {
        try (var response = sendGetRequest(List.of("v3", "transferprocesses", transferId))) {
            String data = response.body().string();
            return objectMapper.readTree(data);
        }
    }

    /**
     * Sends a request to the own control plane in order to receive
     * a list of all transfers.
     *
     * @return The response
     * @throws IOException If the connection to your control plane fails
     */
    public Response getAllTransfers() throws IOException {
        var requestBody = edcRequestBodyBuilder.buildTransfersRequestBody();
        log.debug("GetAllTransfers Request: {}", requestBody.toPrettyString());
        return sendPostRequest(requestBody, List.of("v3", "transferprocesses", "request"));
    }

    /**
     * Sends a request to the own control plane in order to receive
     * the contract agreement with the given contractAgreementId
     *
     * @param contractAgreementId The contractAgreement's Id
     * @return The contractAgreement
     * @throws IOException If the connection to your control plane fails
     */
    public String getContractAgreement(String contractAgreementId) throws IOException {
        try (var response = sendGetRequest(List.of("v3", "contractagreements", contractAgreementId))) {
            return response.body().string();
        }
    }

    /**
     * Util method for sending a post request the given endpoint
     * in order to initiate a proxy pull request.
     * Any caller of this method has the responsibility to close
     * the returned Response object after using it.
     *
     * @param url               The URL of an endpoint you received to perform a pull request
     * @param authKey           The authKey to be used in the HTTP request header
     * @param authCode          The authCode to be used in the HTTP request header
     * @param requestBodyString The request body in JSON format as String
     * @return The response from the endpoint defined in the url (which is usually the other party's data plane), carrying the asset payload
     */
    public Response postProxyPullRequest(String url, String authKey, String authCode, String requestBodyString) {
        try {
            RequestBody requestBody = RequestBody.create(requestBodyString, MediaType.parse("application/json"));
            Request request = new Request.Builder()
                .url(url)
                .header(authKey, authCode)
                .post(requestBody)
                .build();
            return CLIENT.newCall(request).execute();
        } catch (Exception e) {
            log.error("Failed to send Proxy Pull request to " + url, e);
            throw new RuntimeException(e);
        }
    }

    public Response getProxyPullRequest(String url, String authKey, String authCode, String[] pathParams) {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
        for (var pathSegment : pathParams) {
            urlBuilder.addPathSegment(pathSegment);
        }
        try {
            var request = new Request.Builder()
                .get()
                .url(urlBuilder.build())
                .header(authKey, authCode)
                .build();
            return CLIENT.newCall(request).execute();
        } catch (Exception e) {
            log.error("ProxyPull GET Request failed ", e);
            return null;
        }
    }

    private JsonNode postAssetToPartner(Partner partner, AssetType type, JsonNode payload, int retries) {
        if (retries < 0) {
            return null;
        }

        boolean failed = true;
        String partnerDspUrl = partner.getEdcUrl();

        String assetId = switch (type) {
            case NOTIFICATION -> variablesService.getNotificationApiAssetId();
            case DATA_EXCHANGE_REQUEST -> variablesService.getDataExchangeRequestApiAssetId();
            case DIGITAL_TWIN_EVENT -> variablesService.getDigitalTwinEventApiAssetId();
            default -> throw new IllegalArgumentException("Unsupported type " + type);
        };

        try {
            String contractId = edcContractMappingService.getContractId(partner, type, assetId, partnerDspUrl);

            if (contractId == null) {
                log.info("Need Contract for {} with {}", type, partner.getBpnl());

                boolean negotiated = switch (type) {
                    case NOTIFICATION -> negotiateContractForNotification(partner, type);
                    case DATA_EXCHANGE_REQUEST -> negotiateContractForDataExchangeRequest(partner, type);
                    case DIGITAL_TWIN_EVENT -> negotiateContractForDigitalTwinEvent(partner, type);
                    default -> throw new IllegalArgumentException("Unsupported type " + type);
                };

                if (negotiated) {
                    contractId = edcContractMappingService.getContractId(partner, type, assetId, partnerDspUrl);
                } else {
                    log.error("Failed to contract for {} with {}", type, partner.getBpnl());
                    return postAssetToPartner(partner, type, payload, retries - 1);
                }
            }

            var transferResp = initiateProxyPullTransfer(partner, contractId, partnerDspUrl);
            log.debug("Transfer Request {}", transferResp.toPrettyString());
            String transferId = transferResp.get("@id").asText();

            try {
                EdrDto edrDto = getAndAwaitEdrDto(transferId);
                log.info("Received EDR data for {} with {}", assetId, partner.getEdcUrl());

                if (edrDto == null) {
                    log.error("Failed to obtain EDR data for {} with {}", assetId, partner.getEdcUrl());

                    return postAssetToPartner(partner, type, payload, retries - 1);
                }

                try (var response = postProxyPullRequest(
                    edrDto.endpoint(),
                    edrDto.authKey(),
                    edrDto.authCode(),
                    objectMapper.writeValueAsString(payload)
                )) {
                    if (response.isSuccessful()) {
                        String responseString = response.body().string();
                        failed = false;
                        return objectMapper.readTree(responseString);
                    }

                    switch (type) {
                        case NOTIFICATION -> log.error("Failed to post Notification to Partner.");
                        case DATA_EXCHANGE_REQUEST -> log.error("Failed to post Data Exchange Request to Partner.");
                        case DIGITAL_TWIN_EVENT -> log.error("Failed to post Digital Twin Event to Partner.");  
                        default -> throw new IllegalArgumentException("Unsupported type " + type);
                    }
                }
            } finally {
                if (transferId != null) {
                    terminateTransfer(transferId);
                }
            }
        } catch (Exception e) {
            log.error("Error in Transfer Request for {} at {}", type, partner.getBpnl(), e);
        } finally {
            if (failed) {
                log.warn("Invalidating Contract data for {} with {}", type, partner.getBpnl());
                edcContractMappingService.putContractId(partner, type, assetId, partnerDspUrl, null);
            }
        }

        return postAssetToPartner(partner, type, payload, retries - 1);
    }

    private JsonNode getSubmodelFromPartner(MaterialPartnerRelation mpr, AssetType type, DirectionEnum direction, int retries) {
        if (retries < 0) {
            return null;
        }
        Partner partner = mpr.getPartner();
        SubmodelData submodelData = switch (type) {
            case DTR -> throw new IllegalArgumentException("DTR not supported");
            case DIGITAL_TWIN_EVENT -> throw new IllegalArgumentException("DigitalTwinEvent not supported");
            case ITEM_STOCK_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.ITEM_STOCK_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PRODUCTION_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.PRODUCTION_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DEMAND_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DEMAND_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DELIVERY_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DELIVERY_SUBMODEL.URN_SEMANTIC_ID, direction);
            case NOTIFICATION -> throw new IllegalArgumentException("DemandAndCapacityNotification not supported");
            case DAYS_OF_SUPPLY -> fetchSubmodelDataByDirection(mpr, AssetType.DAYS_OF_SUPPLY.URN_SEMANTIC_ID, direction);
            case DATA_EXCHANGE_REQUEST -> throw new IllegalArgumentException("DataExchangeRequest not supported");
            case ITEM_STOCK_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.ITEM_STOCK_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DELIVERY_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DELIVERY_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PRODUCTION_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.PRODUCTION_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case SINGLE_LEVEL_BOM_AS_PLANNED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.SINGLE_LEVEL_BOM_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case SINGLE_LEVEL_USAGE_AS_PLANNED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.SINGLE_LEVEL_USAGE_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PART_TYPE_INFORMATION_LEGACY_SUBMODEL -> fetchSubmodelData(mpr, AssetType.PART_TYPE_INFORMATION_LEGACY_SUBMODEL.URN_SEMANTIC_ID, mpr.getPartnerMaterialNumber(), mpr.getPartner().getBpnl());
            case PART_TYPE_INFORMATION_SUBMODEL -> fetchSubmodelData(mpr, AssetType.PART_TYPE_INFORMATION_SUBMODEL.URN_SEMANTIC_ID, mpr.getPartnerMaterialNumber(), mpr.getPartner().getBpnl());
        };
        boolean failed = true;
        try {
            String assetId = submodelData.assetId();
            String partnerDspUrl = submodelData.dspUrl();
            String submodelContractId = edcContractMappingService.getContractId(partner, type, assetId, partnerDspUrl);
            if (submodelContractId == null) {
                log.info("Need Contract for " + type + " with " + partner.getBpnl());
                if (negotiateContractForSubmodel(mpr, type, direction)) {
                    submodelContractId = edcContractMappingService.getContractId(partner, type, assetId, partnerDspUrl);
                } else {
                    log.error("Failed to contract for " + type + " with " + partner.getBpnl());
                    return getSubmodelFromPartner(mpr, type, direction, --retries);
                }
            }
            if (!partner.getEdcUrl().equals(partnerDspUrl)) {
                log.warn("Diverging Edc Urls for Partner: " + partner.getBpnl() + " and type " + type);
                log.warn("General Partner EdcUrl: " + partner.getEdcUrl());
                log.warn("URL from AAS: " + partnerDspUrl);
            }
            // Request EdrToken
            var transferResp = initiateProxyPullTransfer(partner, submodelContractId, partnerDspUrl);
            log.debug("Transfer Request {}", transferResp.toPrettyString());
            String transferId = transferResp.get("@id").asText();
            // try proxy pull and terminate request
            try {
                EdrDto edrDto = getAndAwaitEdrDto(transferId);
                log.info("Received EDR data for " + assetId + " with " + partner.getEdcUrl());
                if (edrDto == null) {
                    log.error("Failed to obtain EDR data for " + assetId + " with " + partner.getEdcUrl());
                    return doSubmodelRequest(type, mpr, direction, --retries);
                }
                if (!submodelData.href().startsWith(edrDto.endpoint())) {
                    log.warn("Diverging URLs in ItemStock Submodel request");
                    log.warn("href: " + submodelData.href());
                    log.warn("Data plane base URL from EDR: " + edrDto.endpoint());
                }
                try (var response = getProxyPullRequest(submodelData.href, edrDto.authKey(), edrDto.authCode(), new String[]{type.REPRESENTATION})) {
                    if (response.isSuccessful()) {
                        String responseString = response.body().string();
                        failed = false;
                        return objectMapper.readTree(responseString);
                    }
                }
            } finally {
                if (transferId != null) {
                    terminateTransfer(transferId);
                }
            }
        } catch (Exception e) {
            log.error("Error in Submodel Transfer Request for " + type + " at " + partner.getBpnl(), e);
        } finally {
            if (failed) {
                log.warn("Invalidating Contract data for " + type + " with " + partner.getBpnl());
                edcContractMappingService.putContractId(partner, type, submodelData.assetId(), submodelData.dspUrl(), null);
            }
        }
        return getSubmodelFromPartner(mpr, type, direction, --retries);
    }

    /**
     * Get the EDR via edr api and retry multiple times in case the EDR has not yet been available
     *
     * @param transferProcessId to get the EDR for, not null
     * @return edr received, or null if not yet available
     * @throws InterruptedException if thread was not able to sleep
     */
    private @Nullable EdrDto getAndAwaitEdrDto(String transferProcessId) throws InterruptedException, IOException {
        for (int i = 0; i < 100; i++) {
            Thread.sleep(100);
            JsonNode transferResp = getTransferState(transferProcessId);
            if ("STARTED".equals(transferResp.get("state").asText())) {
                break;
            }
        }
        EdrDto edrDto = null;
        // retry, if Data Space Protocol / Data Plane Provisioning communication needs time to prepare
        for (int i = 0; i < 100; i++) {
            edrDto = getEdrForTransferProcessId(transferProcessId, 2);
            if (edrDto != null) {
                break;
            }
            Thread.sleep(100);
        }
        return edrDto;
    }

    public JsonNode doSubmodelRequest(AssetType type, MaterialPartnerRelation mpr, DirectionEnum direction, int retries) {
        if (retries < 0) {
            return null;
        }
        var data = getSubmodelFromPartner(mpr, type, direction, 1);
        if (data == null) {
            return doSubmodelRequest(type, mpr, direction, --retries);
        }
        return data;
    }

    public JsonNode doNotificationPostRequest(Partner partner, JsonNode body) {
        return postAssetToPartner(partner, AssetType.NOTIFICATION, body, 2);
    }

    public JsonNode doDataExchangeRequestPostRequest(Partner partner, JsonNode body) {
        return postAssetToPartner(partner, AssetType.DATA_EXCHANGE_REQUEST, body, 2);
    }

    public JsonNode doDataExchangeApprovalPostRequest(Partner partner, JsonNode body) {
        return postAssetToPartner(partner, AssetType.DATA_EXCHANGE_REQUEST, body, 2);
    }

    public JsonNode doDigitalTwinEventPostRequest(Partner partner, JsonNode body) {
        return postAssetToPartner(partner, AssetType.DIGITAL_TWIN_EVENT, body, 2);
    }

    private boolean negotiateForPartnerDtr(Partner partner) {
        try {
            Map<String, String> equalFilters = new HashMap<>();
            equalFilters.put(JsonLdConstants.CX_COMMON_NAMESPACE + "version", "3.0");
            equalFilters.put(
                "'" + JsonLdConstants.DCT_NAMESPACE + "type'.'@id'",
                JsonLdConstants.CX_TAXO_NAMESPACE + "DigitalTwinRegistry"
            );
            DspaceVersionParams dspaceVersionParams = getPartnerDspaceVersionParams(partner.getBpnl(), partner.getEdcUrl());
            var responseNode = getCatalog(dspaceVersionParams, equalFilters);
            responseNode = jsonLdUtils.expand(responseNode, partner.getPolicyProfileVersion());
            log.debug("Catalog response after expansion: {}", responseNode);

            // per specifciation jsonLd wraps into an array if multiple entries, thus take first entry as we get only one contract.
            if (responseNode.isArray()) {
                responseNode = responseNode.get(0);
            }

            var catalogArray = responseNode.get(JsonLdConstants.DCAT_NAMESPACE + "dataset");
            // If there is exactly one asset, the catalogContent will be a JSON object.
            // In all other cases catalogContent will be a JSON array.
            // For the sake of uniformity we will embed a single object in an array.
            if (catalogArray.isObject()) {
                catalogArray = objectMapper.createArrayNode().add(catalogArray);
            }
            JsonNode targetCatalogEntry = null;
            JsonNode targetPolicy = null;
            for (JsonNode entry : catalogArray) {
                Optional<JsonNode> acceptablePolicy = findAcceptablePolicy(entry, partner.getPolicyProfileVersion(), dtrAcceptedPurposes());
                if (acceptablePolicy.isPresent()) {
                    targetCatalogEntry = entry;
                    targetPolicy = acceptablePolicy.get();
                    break;
                }
            }

            if (targetCatalogEntry == null) {
                log.error("Could not find asset for DigitalTwinRegistry at partner " + partner.getBpnl() + "'s catalog");
                log.warn("Could not find DTR asset with acceptable policy");
                return false;
            }
            String assetId = targetCatalogEntry.get("@id").asText();
            log.debug("Found contract offer for asset {}", assetId);
            JsonNode negotiationResponse = initiateNegotiation(partner, assetId, targetPolicy);
            String negotiationId = negotiationResponse.get("@id").asText();
            log.info("Started negotiation with id {}", negotiationId);
            // Await confirmation of contract and contractId
            String contractId = null;
            for (int i = 0; i < 100; i++) {
                Thread.sleep(100);
                var responseObject = getNegotiationState(negotiationId);
                if ("FINALIZED".equals(responseObject.get("state").asText())) {
                    contractId = responseObject.get("contractAgreementId").asText();
                    log.info("Contracted DTR with contractAgreementId {}", contractId);
                    break;
                }
            }
            if (contractId == null) {
                var negotiationState = getNegotiationState(negotiationId);
                log.warn("no contract id, last negotiation state: \n" + negotiationState.toPrettyString());
                log.error("Failed to obtain " + assetId + " from " + partner.getEdcUrl());
                return false;
            }
            log.info("Got contract for DTR api with partner {}", partner.getBpnl());
            edcContractMappingService.putDtrContractData(partner, assetId, contractId);
            return true;
        } catch (Exception e) {
            log.error("Error in Negotiation for DTR of " + partner.getBpnl(), e);
            return false;
        }
    }

    private SubmodelData fetchSubmodelDataByDirection(MaterialPartnerRelation mpr, String semanticId, DirectionEnum direction) {
        String manufacturerPartId = switch (direction) {
            case INBOUND -> mpr.getMaterial().getOwnMaterialNumber();
            case OUTBOUND -> mpr.getPartnerMaterialNumber();
        };
        String manufacturerId = switch (direction) {
            case INBOUND -> variablesService.getOwnBpnl();
            case OUTBOUND -> mpr.getPartner().getBpnl();
        };
        return fetchSubmodelData(mpr, semanticId, manufacturerPartId, manufacturerId);
    }

    private record SubmodelData(String assetId, String dspUrl, String href) {
    }

    private record EdrDto(String authKey, String authCode, String endpoint){
    }

    private SubmodelData fetchSubmodelData(MaterialPartnerRelation mpr, String semanticId, String manufacturerPartId, String manufacturerId) {
        JsonNode submodelDescriptors = getAasSubmodelDescriptors(manufacturerPartId, manufacturerId, mpr, 1);
        for (var submodelDescriptor : submodelDescriptors) {
            var semanticIdObject = submodelDescriptor.get("semanticId");
            var keys = semanticIdObject.get("keys");
            for (var key : keys) {
                var keyType = key.get("type").asText();
                var keyValue = key.get("value").asText();
                if ("GlobalReference".equals(keyType) && semanticId.equals(keyValue)) {
                    var endpoints = submodelDescriptor.get("endpoints");
                    var endpoint = endpoints.get(0);
                    var interfaceObject = endpoint.get("interface").asText();
                    if ("SUBMODEL-3.0".equals(interfaceObject)) {
                        var protocolInformationObject = endpoint.get("protocolInformation");
                        String href = protocolInformationObject.get("href").asText();
                        String subProtocolBodyData = protocolInformationObject.get("subprotocolBody").asText();
                        var subProtocolElements = subProtocolBodyData.split(";");
                        String assetId = subProtocolElements[0].replace("id=", "");
                        String dspUrl = subProtocolElements[subProtocolElements.length - 1].replace("dspEndpoint=", "");
                        if (!urlPattern.matcher(dspUrl).matches()) {
                            log.error("Found invalid URL Submodel Descriptor: " + dspUrl);
                        }
                        return new SubmodelData(assetId, dspUrl, href);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Queries the dtr of a partner for the given mpr / material and returns submodel descriptors
     * <p>
     * Method assumes that the query at dtr only finds one shell (else take first entry)
     *
     * @param manufacturerPartId material number of the supplier party
     * @param manufacturerId     bpnl of the supplier party
     * @param mpr                containing the mapping between material and partner to lookup at dtr
     * @param retries            number of times to retry in case the shell could not (yet) been found
     * @return array of submodelDescriptors of the found shell
     */
    private JsonNode getAasSubmodelDescriptors(String manufacturerPartId, String manufacturerId, MaterialPartnerRelation mpr, int retries) {
        if (retries < 0) {
            log.error("AasSubmodelDescriptors Request failed for " + manufacturerPartId + " and " + manufacturerId);
            return null;
        }

        // A criticalFailure indicates that the connection to the partner's DTR could not be established at all
        // or delivers a completely unexpected response. This is assumed to be true at first, and will be set to false
        // if a response was received that contains the expected answer or at least an empty result.
        boolean criticalFailure = true;
        Partner partner = mpr.getPartner();
        try {
            var dtrContractData = edcContractMappingService.getDtrAssetAndContractId(partner);
            String assetId = dtrContractData[0];
            String contractId = dtrContractData[1];
            if (contractId == null || assetId == null) {
                if (!negotiateForPartnerDtr(partner)) {
                    return getAasSubmodelDescriptors(manufacturerPartId, manufacturerId, mpr, --retries);
                }
                dtrContractData = edcContractMappingService.getDtrAssetAndContractId(partner);
                assetId = dtrContractData[0];
                contractId = dtrContractData[1];
            }
            var transferResp = initiateProxyPullTransfer(partner, contractId);
            String transferId = transferResp.get("@id").asText();
            try {
                EdrDto edrDto = getAndAwaitEdrDto(transferId);
                if (edrDto == null) {
                    log.error("Failed to obtain EDR data for " + assetId + " with " + partner.getEdcUrl());
                    return getAasSubmodelDescriptors(manufacturerPartId, manufacturerId, mpr, --retries);
                } else {
                    log.info("Received EDR data for " + assetId + " with " + partner.getEdcUrl());
                }
                // expected per CX-0002: dtr base url should contain /api/v3
                HttpUrl.Builder urlBuilder = HttpUrl.parse(edrDto.endpoint()).newBuilder()
                    .addPathSegment("lookup")
                    .addPathSegment("shells");
                String query = "{\"name\":\"manufacturerPartId\",\"value\":\"" + manufacturerPartId + "\"}";
                query += ",{\"name\":\"digitalTwinType\",\"value\":\"PartType\"}";
                query += ",{\"name\":\"manufacturerId\",\"value\":\"" + manufacturerId + "\"}";
                String encodedQuery = Base64.getEncoder().encodeToString(query.getBytes(StandardCharsets.UTF_8));
                urlBuilder.addQueryParameter("assetIds", encodedQuery);
                var request = new Request.Builder()
                    .get()
                    .header(edrDto.authKey(), edrDto.authCode())
                    .url(urlBuilder.build())
                    .build();
                try (var response = CLIENT.newCall(request).execute()) {
                    var bodyString = response.body().string();
                    var jsonResponse = objectMapper.readTree(bodyString);
                    var resultArray = jsonResponse.get("result");
                    if (resultArray != null && resultArray.isArray() && !resultArray.isEmpty()) {
                        if (resultArray.size() > 1) {
                            log.warn("Found more than one result for query " + query);
                            log.info(resultArray.toPrettyString());
                        }
                        String aasId = resultArray.get(0).asText();
                        // expected per CX-0002: dtr base url should contain /api/v3
                        urlBuilder = HttpUrl.parse(edrDto.endpoint()).newBuilder()
                            .addPathSegment("shell-descriptors");
                        String base64AasId = Base64.getEncoder().encodeToString(aasId.getBytes(StandardCharsets.UTF_8));
                        urlBuilder.addPathSegment(base64AasId);
                        request = new Request.Builder()
                            .get()
                            .header(edrDto.authKey(), edrDto.authCode())
                            .url(urlBuilder.build())
                            .build();
                        try (var response2 = CLIENT.newCall(request).execute()) {
                            var body2String = response2.body().string();
                            var aasJson = objectMapper.readTree(body2String);
                            var submodelDescriptors = aasJson.get("submodelDescriptors");
                            if (submodelDescriptors != null) {
                                criticalFailure = false;
                                return submodelDescriptors;
                            } else {
                                log.warn("No SubmodelDescriptors found in DTR shell-descriptors response:\n" + aasJson.toPrettyString());
                            }
                        }
                    } else {
                        if (resultArray != null) {
                            if (resultArray.isArray() && resultArray.isEmpty()) {
                                log.warn("Empty Result array received");
                                criticalFailure = false;
                            } else {
                                log.warn("Unexpected Response for DTR lookup with query " + query + "\n" + resultArray.toPrettyString());
                            }
                        } else {
                            log.warn("No Result Array received in DTR lookup response: \n" + jsonResponse.toPrettyString());
                        }
                    }
                }

            } finally {
                if (transferId != null) {
                    terminateTransfer(transferId);
                }
            }
        } catch (Exception e) {
            log.error("Error in AasSubmodelDescriptor Request for " + mpr + " and manufacturerPartId " + manufacturerPartId, e);
            return getAasSubmodelDescriptors(manufacturerPartId, manufacturerId, mpr, --retries);
        } finally {
            if (criticalFailure) {
                log.warn("Invalidating DTR contract data");
                edcContractMappingService.putDtrContractData(partner, null, null);
            }
        }
        return getAasSubmodelDescriptors(manufacturerPartId, manufacturerId, mpr, --retries);
    }

    /**
     * Requests an EDR for the communication from edc
     * <p>
     * The edc already handles the expiry as configured in the provider data plane and refreshs the token before
     * answering.
     *
     * @param transferProcessId to get the EDR for
     * @return unpersisted EdrDto.
     */
    private EdrDto getEdrForTransferProcessId(String transferProcessId, int retries) {
        if (retries < 0) return null;
        boolean failed = true;
        try (Response response = sendGetRequest(
            List.of("v3", "edrs", transferProcessId, "dataaddress"),
            Map.of("auto_refresh", "true"))
        ) {
            if (response.isSuccessful() && response.body() != null) {
                JsonNode responseObject = objectMapper.readTree(response.body().string());

                String dataPlaneEndpoint = responseObject.get("endpoint").asText();
                String authToken = responseObject.get("authorization").asText();
                if (dataPlaneEndpoint != null && authToken != null) {
                    EdrDto edr = new EdrDto("Authorization", authToken, dataPlaneEndpoint);
                    log.debug("Requested EDR successfully: {}", edr);
                    failed = false;
                    return edr;
                }
            }
        } catch (Exception e) {
            log.error("EDR token for transfer process with ID {} could not be obtained", transferProcessId);
        } finally {
            if (failed && --retries >= 0) {
                try {
                    Thread.sleep(100);
                } catch (Exception e1) {
                    log.error("Sleep interrupted", e1);
                }
            }
        }
        return getEdrForTransferProcessId(transferProcessId, retries);

    }

    /**
     * Terminate the transfer with reason "Transfer done.
     *
     * @param transferProcessId to terminate
     */
    private void terminateTransfer(String transferProcessId) {

        JsonNode body = edcRequestBodyBuilder.buildTransferProcessTerminationBody("Transfer done.");

        try (Response response = sendPostRequest(body, List.of("v3", "transferprocesses", transferProcessId, "terminate"))) {

            JsonNode resultNode = objectMapper.readTree(response.body().string());
            if (!response.isSuccessful()) {
                log.error(
                    "Transfer process with id {} could not be termianted; status code {}, reason: {}",
                    transferProcessId,
                    response.code(),
                    resultNode.get("message").asText("MESSAGE NOT FOUND")
                );
            } else {
                log.info("Terminated transfer process with id {}.", transferProcessId);
            }
        } catch (IOException e) {
            log.error("Error while trying to terminate transfer: ", e);
        }
    }

    /**
     * Tries to negotiate for a partner's Submodel API.<p>
     * If successful, the contractId as well as the assetId
     * are stored to the EdcContractMapping of that partner
     * and can be retrieved from there to be used in later
     * transfer requests for that api asset.
     *
     * @param mpr       The mpr indicating the partner and material in question
     * @param type      The SubmodelType (DTR is not supported)
     * @param direction May be null if the SubmodelType is not direction-sensitive
     * @return true, if a contract was successfully negotiated
     */

    private boolean negotiateContractForSubmodel(MaterialPartnerRelation mpr, AssetType type, DirectionEnum direction) {
        Partner partner = mpr.getPartner();
        SubmodelData submodelData = switch (type) {
            case DTR -> throw new IllegalArgumentException("DTR not supported");
            case DIGITAL_TWIN_EVENT -> throw new IllegalArgumentException("DigitalTwinEvent not supported");
            case ITEM_STOCK_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.ITEM_STOCK_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PRODUCTION_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.PRODUCTION_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DEMAND_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DEMAND_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DELIVERY_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DELIVERY_SUBMODEL.URN_SEMANTIC_ID, direction);
            case NOTIFICATION -> throw new IllegalArgumentException("DemandAndCapacityNotification not supported");
            case DAYS_OF_SUPPLY -> fetchSubmodelDataByDirection(mpr, AssetType.DAYS_OF_SUPPLY.URN_SEMANTIC_ID, direction);
            case DATA_EXCHANGE_REQUEST -> throw new IllegalArgumentException("DataExchangeRequest not supported");
            case ITEM_STOCK_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.ITEM_STOCK_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case DELIVERY_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.DELIVERY_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PRODUCTION_ANONYMIZED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.PRODUCTION_ANONYMIZED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case PART_TYPE_INFORMATION_LEGACY_SUBMODEL ->  fetchSubmodelData(mpr, AssetType.PART_TYPE_INFORMATION_LEGACY_SUBMODEL.URN_SEMANTIC_ID, mpr.getPartnerMaterialNumber(), mpr.getPartner().getBpnl());
            case PART_TYPE_INFORMATION_SUBMODEL -> fetchSubmodelData(mpr, AssetType.PART_TYPE_INFORMATION_SUBMODEL.URN_SEMANTIC_ID, mpr.getPartnerMaterialNumber(), mpr.getPartner().getBpnl());
            case SINGLE_LEVEL_BOM_AS_PLANNED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.SINGLE_LEVEL_BOM_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID, direction);
            case SINGLE_LEVEL_USAGE_AS_PLANNED_SUBMODEL -> fetchSubmodelDataByDirection(mpr, AssetType.SINGLE_LEVEL_USAGE_AS_PLANNED_SUBMODEL.URN_SEMANTIC_ID, direction);
        };
        Map<String, String> equalFilters = new HashMap<>();
        // use only assetId and version (previously semanticId, submodel type, no assetId) to follow all conventions:
        // - asset per asset type per material
        // - asset per asset type
        // - asset for submodel bundle
        equalFilters.put(JsonLdConstants.CX_COMMON_NAMESPACE + "version", "3.0");
        equalFilters.put(JsonLdConstants.EDC_NAMESPACE + "id", submodelData.assetId);

        return negotiateContract(partner, submodelData.assetId(), type, submodelData.dspUrl(), equalFilters);
    }

    public boolean negotiateContractForNotification(Partner partner, AssetType type) {
        Map<String, String> equalFilters = new HashMap<>();
        equalFilters.put(JsonLdConstants.CX_COMMON_NAMESPACE + "version", "1.0");
        equalFilters.put(
            "'" + JsonLdConstants.DCT_NAMESPACE + "type'.'@id'",
            JsonLdConstants.CX_TAXO_NAMESPACE + "DemandAndCapacityNotificationApi"
        );
        return negotiateContract(partner, variablesService.getNotificationApiAssetId(), type, partner.getEdcUrl(), equalFilters);
    }

    public boolean negotiateContractForDataExchangeRequest(Partner partner, AssetType type) {
        Map<String, String> equalFilters = new HashMap<>();
        equalFilters.put(JsonLdConstants.CX_COMMON_NAMESPACE + "version", "1.0");
        equalFilters.put(
            "'" + JsonLdConstants.DCT_NAMESPACE + "type'.'@id'",
            JsonLdConstants.CX_TAXO_NAMESPACE + "DataExchangeRequestApi"
        );
        return negotiateContract(partner, variablesService.getDataExchangeRequestApiAssetId(), type, partner.getEdcUrl(), equalFilters);
    }

    public boolean negotiateContractForDigitalTwinEvent(Partner partner, AssetType type) {
        Map<String, String> equalFilters = new HashMap<>();
        equalFilters.put(JsonLdConstants.CX_COMMON_NAMESPACE + "version", "3.0");
        equalFilters.put(
            "'" + JsonLdConstants.DCT_NAMESPACE + "type'.'@id'",
            JsonLdConstants.CX_TAXO_NAMESPACE + "DigitalTwinEventAPI"
        );
        return negotiateContract(partner, variablesService.getDigitalTwinEventApiAssetId(), type, partner.getEdcUrl(), equalFilters);
    }

    public boolean negotiateContract(Partner partner, String assetId, AssetType type, String dspUrl, Map<String, String> equalFilters) {
        try {
            DspaceVersionParams dspaceVersionParams = getPartnerDspaceVersionParams(partner.getBpnl(), dspUrl);
            var responseNode = getCatalog(dspaceVersionParams, equalFilters);
            responseNode = jsonLdUtils.expand(responseNode, partner.getPolicyProfileVersion());

            // per specifciation jsonLd wraps into an array if multiple entries, thus take first entry as we get only one contract.
            if (responseNode.isArray()) {
                responseNode = responseNode.get(0);
            }

            var catalogArray = responseNode.get(JsonLdConstants.DCAT_NAMESPACE + "dataset");

            // If there is exactly one asset, the catalogContent will be a JSON object.
            // In all other cases catalogContent will be a JSON array.
            // For the sake of uniformity we will embed a single object in an array.
            if (catalogArray.isObject()) {
                catalogArray = objectMapper.createArrayNode().add(catalogArray);
            }

            JsonNode targetCatalogEntry = null;
            JsonNode targetPolicy = null;
            if (!catalogArray.isEmpty()) {
                if (catalogArray.size() > 1) {
                    log.debug("Muliple contract offers found! Will take the first with supported policy \n" + catalogArray.toPrettyString());
                }

                for (JsonNode entry : catalogArray) {
                    Optional<JsonNode> acceptablePolicy = findAcceptablePolicy(entry, partner.getPolicyProfileVersion(), purisAcceptedPurposes());
                    if (acceptablePolicy.isPresent()) {
                        targetCatalogEntry = entry;
                        targetPolicy = acceptablePolicy.get();
                        break;
                    }
                    log.info(
                        "Contract offer did not match Framework Policy {} and Contract Policy {}:\n{}",
                        variablesService.getPurisFrameworkAgreementWithVersion(),
                        variablesService.getPurisPurposeWithVersion(),
                        entry.toPrettyString()
                    );
                }
            }

            if (targetCatalogEntry == null) {
                log.error("Could not find asset for " + type + " at partner " + partner.getBpnl() + "'s catalog");
                log.warn("CATALOG CONTENT \n" + catalogArray.toPrettyString());
                return false;
            }
            String catalogAssetId = targetCatalogEntry.get("@id").asText();
            JsonNode negotiationResponse = initiateNegotiation(catalogAssetId, targetPolicy, dspaceVersionParams);
            String negotiationId = negotiationResponse.get("@id").asText();
            // Await confirmation of contract and contractId
            String contractId = null;
            for (int i = 0; i < 100; i++) {
                Thread.sleep(100);
                var responseObject = getNegotiationState(negotiationId);
                if ("FINALIZED".equals(responseObject.get("state").asText())) {
                    contractId = responseObject.get("contractAgreementId").asText();
                    break;
                }
            }
            if (contractId == null) {
                var negotiationState = getNegotiationState(negotiationId);
                log.error("Failed to obtain " + type + " from " + partner.getEdcUrl() + ", last negotiation state: \n"
                    + negotiationState.toPrettyString());
                return false;
            }
            log.info("Putting new ContractId" + contractId + "for " + type + " api with partner " + partner.getBpnl());
            edcContractMappingService.putContractId(partner, type, assetId, dspUrl, contractId);
            log.info("Got contract for " + type + " api with partner " + partner.getBpnl());
            return true;

        } catch (Exception e) {
            log.error("Error in negotiation for " + type, e);
            return false;
        }
    }

    /**
     *
     * @param cxId                          the partner's CatenaX-Id of the material
     * @param partSitesInformationAsPlanned the sites of the partner for the material
     */
    public record PartnerPartTypeInformation(String cxId, Set<PartSitesInformationAsPlanned> partSitesInformationAsPlanned) {
    }

    /**
     * Fetches the PartTypeInformation for the material in the given MaterialPartnerRelation from the partner.
     * <p>
     * PartTypeInformation 2.0.0 is attempted first, since it is the version used by default.
     * Only if the partner does not offer it, the legacy version 1.0.0 is used as a fallback.
     *
     * @param mpr the MaterialPartnerRelation
     * @return the partner's PartTypeInformation, or null if no CX Id could be obtained
     */
    public PartnerPartTypeInformation getPartTypeInformation(MaterialPartnerRelation mpr) {
        PartnerPartTypeInformation result = fetchPartTypeInformation(mpr, AssetType.PART_TYPE_INFORMATION_SUBMODEL);
        if (result != null) return result;
        log.info("PartTypeInformation 2.0.0 unavailable at partner {} for {}, falling back to 1.0.0", mpr.getPartner().getBpnl(), mpr.getMaterial().getOwnMaterialNumber());
        result = fetchPartTypeInformation(mpr, AssetType.PART_TYPE_INFORMATION_LEGACY_SUBMODEL);
        if (result == null) {
            log.error("Could not obtain partner CX id for {} from {} via either PartTypeInformation version", mpr.getMaterial().getOwnMaterialNumber(), mpr.getPartner().getBpnl());
        }
        return result;
    }

    private PartnerPartTypeInformation fetchPartTypeInformation(MaterialPartnerRelation mpr, AssetType type) {
        String cxIdProperty = switch (type) {
            case PART_TYPE_INFORMATION_SUBMODEL -> "globalAssetId";
            case PART_TYPE_INFORMATION_LEGACY_SUBMODEL -> "catenaXId";
            default -> throw new IllegalArgumentException("Unsupported type for PartTypeInformation: " + type);
        };
        String siteIdProperty = type == AssetType.PART_TYPE_INFORMATION_SUBMODEL ? "siteId" : "catenaXsiteId";
        try {
            var data = getSubmodelFromPartner(mpr, type, null, 1);
            if (data == null) {
                return null;
            }
            var cxIdNode = data.get(cxIdProperty);
            if (cxIdNode == null || cxIdNode.isNull()) {
                return null;
            }
            return new PartnerPartTypeInformation(cxIdNode.asText(), parsePartSitesInformation(data.get("partSitesInformationAsPlanned"), siteIdProperty));
        } catch (Exception e) {
            log.warn("Could not obtain {} for {} from partner {}", cxIdProperty, type, mpr.getPartner().getBpnl());
            return null;
        }
    }

    /**
     * Parses the partSitesInformationAsPlanned of a PartTypeInformation SAMM into the 2.0.0 representation.
     * Entries without a site id or with an unknown function are skipped.
     *
     * @param partSitesNode  the partSitesInformationAsPlanned node of the SAMM, may be null
     * @param siteIdProperty the name of the site id property, i.e. 'siteId' (2.0.0) or 'catenaXsiteId' (1.0.0)
     * @return the parsed site information, never null
     */
    static Set<PartSitesInformationAsPlanned> parsePartSitesInformation(JsonNode partSitesNode, String siteIdProperty) {
        Set<PartSitesInformationAsPlanned> result = new HashSet<>();
        if (partSitesNode == null || !partSitesNode.isArray()) {
            return result;
        }
        for (JsonNode partSite : partSitesNode) {
            String siteId = textOrNull(partSite.get(siteIdProperty));
            FunctionEnum function = FunctionEnum.fromValue(textOrNull(partSite.get("function")));
            if (siteId == null || function == null) {
                log.warn("Skipping invalid partSitesInformationAsPlanned entry: {}", partSite.toString().replaceAll("[\\r\\n]", "_"));
                continue;
            }
            result.add(new PartSitesInformationAsPlanned(siteId, function, textOrNull(partSite.get("functionValidFrom")), textOrNull(partSite.get("functionValidUntil"))));
        }
        return result;
    }

    private static String textOrNull(JsonNode node) {
        return node == null || node.isNull() || !node.isValueNode() ? null : node.asText();
    }

    /**
     * Returns the first policy of the given (expanded) catalog entry that this application can fulfill.
     * <p>
     * A dataset may carry more than one offer if several contract definitions target the same asset;
    * it is sufficient that one of them matches. The returned node is the one that must be negotiated,
     *
     * @param catalogEntry     the catalog item containing the desired asset in expanded form
     * @param profileVersion   the policy profile version to validate against
     * @param acceptedPurposes the usage purposes we accept, any one of which satisfies the offer
     * @return the matching offer, or empty if none of them can be fulfilled
     */
    public Optional<JsonNode> findAcceptablePolicy(JsonNode catalogEntry, PolicyProfileVersionEnumeration profileVersion, List<String> acceptedPurposes) {
        log.debug("Testing constraints in the following catalogEntry: \n{}", catalogEntry.toPrettyString());

        JsonNode hasPolicy = catalogEntry.get(JsonLdConstants.ODRL_NAMESPACE + "hasPolicy");
        if (hasPolicy == null || hasPolicy.isNull()) {
            log.debug("Constraint mismatch: no policy found in catalog entry.");
            return Optional.empty();
        }

        // For the sake of uniformity we will embed a single object in an array.
        ArrayNode policies = hasPolicy.isArray() ? (ArrayNode) hasPolicy : objectMapper.createArrayNode().add(hasPolicy);

        for (JsonNode policy : policies) {
            if (testSinglePolicy(policy, profileVersion, acceptedPurposes)) {
                log.info("Contract offer constraints can be fulfilled by PURIS FOSS application (passed).");
                return Optional.of(policy);
            }
        }

        log.debug("None of the {} offered policies could be fulfilled.", policies.size());
        return Optional.empty();
    }

    /**
     * Checks whether a single offer from a catalog entry can be fulfilled by this application.
     * <p>
     * The given policy node must be in expanded form. A rejection here is not an error, since the
     * dataset may offer further policies, see {@link #findAcceptablePolicy}.
     *
     * @param policy         a single expanded odrl:hasPolicy entry
     * @param profileVersion the policy profile version to validate against
     * @param acceptedPurposes the usage purposes we accept, any one of which satisfies the offer
     * @return true, if the offer matches yours, otherwise false
     */
    private boolean testSinglePolicy(JsonNode policy, PolicyProfileVersionEnumeration profileVersion, List<String> acceptedPurposes) {
        var constraint = Optional.ofNullable(policy.get(JsonLdConstants.ODRL_NAMESPACE + "permission"))
            .filter(permission -> permission.isArray() && permission.size() == 1)
            .map(permission -> permission.get(0))
            .map(permission -> permission.get(JsonLdConstants.ODRL_NAMESPACE + "constraint"))
            .filter(constr -> constr.isArray() && constr.size() == 1)
            .map(constr -> constr.get(0))
            .map(con -> con.get(JsonLdConstants.ODRL_NAMESPACE + "and"));

        if (constraint.isEmpty()) {
            log.debug("Constraint mismatch: we expect to have a constraint in permission node.");
            return false;
        }

        for (String rule : new String[] {"obligation", "prohibition"}) {
            var ruleNode = policy.get(JsonLdConstants.ODRL_NAMESPACE + rule);
            boolean test = ruleNode == null || (ruleNode.isArray() && ruleNode.isEmpty());
            if (!test) {
                log.debug("Unexpected {} found, rejecting offer: {}", rule, policy.toPrettyString());
                return false;
            }
        }

        if (!constraint.get().isArray()) {
            log.debug("Constraint mismatch: expected a list of constraints, got: {}", constraint.get());
            return false;
        }

        Optional<JsonNode> frameworkAgreementConstraint = Optional.empty();
        Optional<JsonNode> purposeConstraint = Optional.empty();

        for (JsonNode con : constraint.get()) {
            JsonNode leftOperandNode = con.get(JsonLdConstants.ODRL_NAMESPACE + "leftOperand");
            leftOperandNode = leftOperandNode == null ? null : leftOperandNode.get(0);
            leftOperandNode = leftOperandNode == null ? null : leftOperandNode.get("@id");
            if (leftOperandNode == null) {
                continue;
            }
            if ((profileVersion.CX_POLICY_NAMESPACE + "FrameworkAgreement").equals(leftOperandNode.asText())) {
                frameworkAgreementConstraint = Optional.of(con);
            }
            if ((profileVersion.CX_POLICY_NAMESPACE + "UsagePurpose").equals(leftOperandNode.asText())) {
                purposeConstraint = Optional.of(con);
            }
        }

        if (frameworkAgreementConstraint.isEmpty() || purposeConstraint.isEmpty()) {
            log.debug(
                "Mandatory constraints missing: FrameworkAgreement constraint found: {}, " +
                    "UsagePurpose constraint found: {}",
                frameworkAgreementConstraint.isPresent(),
                purposeConstraint.isPresent()
            );
            return false;
        }

        boolean result = testSingleConstraint(
            frameworkAgreementConstraint,
            profileVersion.CX_POLICY_NAMESPACE + "FrameworkAgreement",
            JsonLdConstants.ODRL_NAMESPACE + "eq",
            List.of(variablesService.getPurisFrameworkAgreementWithVersion())
        );

        result = result && testSingleConstraint(
            purposeConstraint,
            profileVersion.CX_POLICY_NAMESPACE + "UsagePurpose",
            JsonLdConstants.ODRL_NAMESPACE + (profileVersion == PolicyProfileVersionEnumeration.POLICY_PROFILE_2509 ? "isAnyOf" : "eq"),
            acceptedPurposes
        );

        return result;
    }

    private boolean testSingleConstraint(Optional<JsonNode> constraintToTest, String targetLeftOperand, String targetOperator, List<String> acceptedRightOperands) {

        if (constraintToTest.isEmpty()) return false;

        JsonNode con = constraintToTest.get();

        JsonNode leftOperandNode = con.get(JsonLdConstants.ODRL_NAMESPACE + "leftOperand");
        leftOperandNode = leftOperandNode == null ? null : leftOperandNode.get(0);
        leftOperandNode = leftOperandNode == null ? null : leftOperandNode.get("@id");
        if (leftOperandNode == null || !targetLeftOperand.equals(leftOperandNode.asText())) {
            String leftOperand = leftOperandNode == null ? "null" : leftOperandNode.asText();
            log.debug("Left operand '{}' does not equal expected value '{}'.", leftOperand, targetLeftOperand);
            return false;
        }

        JsonNode operatorNode = con.get(JsonLdConstants.ODRL_NAMESPACE + "operator");
        operatorNode = operatorNode == null ? null : operatorNode.get(0);
        operatorNode = operatorNode == null ? null : operatorNode.get("@id");
        if (operatorNode == null || !targetOperator.equals(operatorNode.asText())) {
            String operator = operatorNode == null ? "null" : operatorNode.asText();
            log.info("Operator '{}' does not equal expected value '{}'.", operator, targetOperator);
            return false;
        }

        JsonNode rightOperandNode = con.get(JsonLdConstants.ODRL_NAMESPACE + "rightOperand");
        rightOperandNode = rightOperandNode == null ? null : rightOperandNode.get(0);
        rightOperandNode = rightOperandNode == null ? null : rightOperandNode.get("@value");
        if (rightOperandNode == null || !acceptedRightOperands.contains(rightOperandNode.asText())) {
            String rightOperand = rightOperandNode == null ? "null" : rightOperandNode.asText();
            log.info("Right operand '{}' is none of the accepted values {}.", rightOperand, acceptedRightOperands);
            return false;
        }

        return true;
    }

    /**
     * This method checks if a policy with the given ID already exists in the EDC.
     * It sends a GET request to the EDC to verify the existence of the policy.
     * If the request is successful, it returns true, indicating that the policy exists.
     * If the request fails or an exception occurs, it returns false.
     * 
     * NOTE: This method only checks for the existence of the policy and does not validate its contents.
     * @param policyId  The ID of the policy to check for existence.
     * @return true if the policy exists, false otherwise.
     */
    private boolean isPolicyExisting(String policyId) {
        try (Response policyExists = sendGetRequest(List.of("v3", "policydefinitions", policyId))) {
            return policyExists.isSuccessful();
        } catch(Exception e) {
            log.error("Failed to check if policy definition already exists", e);
            return false;
        }
    }
}
