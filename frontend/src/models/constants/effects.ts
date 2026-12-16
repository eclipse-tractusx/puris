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

import { EffectType } from "@models/types/data/demand-capacity-notification";
import { DirectionType } from "@models/types/data/directionType";

export type Effect = {
    key: EffectType;
    value: string;
};

export const EFFECTS: Effect[] = [
    {
        key: 'demand-reduction',
        value: 'Demand Reduction'
    },
    {
        key: 'demand-increase',
        value: 'Demand Increase'
    },
    {
        key: 'capacity-reduction',
        value: 'Capacity Reduction'
    },
    {
        key: 'capacity-increase',
        value: 'Capacity increase'
    }
] as const;

/**
 * Direction of the materials a notification with the given effect may affect (sender's point of view):
 * capacity effects concern materials the partner buys from us (outbound),
 * demand effects concern materials the partner supplies to us (inbound).
 */
export const EFFECT_MATERIAL_DIRECTION: Record<EffectType, DirectionType> = {
    'capacity-reduction': DirectionType.Outbound,
    'capacity-increase': DirectionType.Outbound,
    'demand-reduction': DirectionType.Inbound,
    'demand-increase': DirectionType.Inbound,
};
