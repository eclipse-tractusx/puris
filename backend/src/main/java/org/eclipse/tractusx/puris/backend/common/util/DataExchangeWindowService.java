/*
 * Copyright (c) 2026 Volkswagen AG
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
 * AI-Disclosure: This file was largely AI-generated. The AI-generated portions are made
 * available under CC0-1.0 and not subject to the project's licence.
 * The human contributor has reviewed and verified that the code is correct.
 *
 * SPDX-License-Identifier: Apache-2.0
 * Assisted-by: Claude Code Opus 5.5
 */
package org.eclipse.tractusx.puris.backend.common.util;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.eclipse.tractusx.puris.backend.common.domain.model.DataExchangeWindow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.Getter;

@Service
public class DataExchangeWindowService {
    @Getter
    private final int windowWeeks;
    private final Clock clock;

    @Autowired
    public DataExchangeWindowService(@Value("${puris.dataexchangewindow.weeks:4}") int windowWeeks) {
        this(windowWeeks, Clock.systemUTC());
    }

    public DataExchangeWindowService(int windowWeeks, Clock clock) {
        if (windowWeeks < 1) {
            throw new IllegalArgumentException(
                "puris.dataexchangewindow.weeks must be at least 1, but was " + windowWeeks);
        }
        this.windowWeeks = windowWeeks;
        this.clock = clock;
    }

    public DataExchangeWindow getCurrentWindow() {
        LocalDate today = LocalDate.now(clock.withZone(ZoneOffset.UTC));
        Instant start = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = today.plusWeeks(windowWeeks).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return new DataExchangeWindow(start, end);
    }
}
