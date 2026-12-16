/*
Copyright (c) 2024 Volkswagen AG
Copyright (c) 2024 Contributors to the Eclipse Foundation

See the NOTICE file(s) distributed with this work for additional
information regarding copyright ownership.

This program and the accompanying materials are made available under the
terms of the Apache License, Version 2.0 which is available at
https://www.apache.org/licenses/LICENSE-2.0.

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations
under the License.

SPDX-License-Identifier: Apache-2.0
*/

import { useFetch } from '@hooks/useFetch';
import { config } from '@models/constants/config';
import { MaterialDescriptor } from '@models/types/data/material-descriptor';
import { BPNL } from '@models/types/edc/bpn';
import { DirectionType } from '@models/types/data/directionType';

/**
 * Fetches the materials related to the given partner, or all materials if no partner is given.
 * If a direction is given, only materials the partner supplies (INBOUND) or buys (OUTBOUND) are fetched;
 * this requires a partner, so nothing is fetched without one.
 */
export const usePartnerMaterials = (partnerBpnl: BPNL | null, direction?: DirectionType) => {
    let url: string | undefined;
    if (partnerBpnl) {
        const directionQuery = direction ? `?direction=${direction}` : '';
        url = `${config.app.BACKEND_BASE_URL}${config.app.ENDPOINT_PARTNER}/${partnerBpnl}/materials${directionQuery}`;
    } else if (!direction) {
        url = `${config.app.BACKEND_BASE_URL}${config.app.ENDPOINT_MATERIALS}`;
    }
    const { data: partnerMaterials, isLoading: isLoadingPartnerMaterial } = useFetch<MaterialDescriptor[]>(url);
    return {
        partnerMaterials,
        isLoadingPartnerMaterial,
    };
}
