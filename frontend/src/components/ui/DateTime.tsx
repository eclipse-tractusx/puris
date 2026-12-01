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
import { DateType, Datepicker } from '@catena-x/portal-shared-components';
import { FormLabel, Stack } from '@mui/material';
import Box from '@mui/material/Box';
import { useEffect, useRef, useState } from 'react';
import { DATE_INPUT_FORMAT } from '@util/date-format';

const isValidTime = (time?: string) => {
    if (!time) {
        return false;
    }
    const splits = time.split(':');
    if (splits.length !== 2) {
        return false;
    }
    const [hours, minutes] = splits;
    if (!/^\d{1,2}$/.test(hours) || !/^\d{2}$/.test(minutes)) {
        return false;
    }
    return parseInt(hours) >= 0 && parseInt(hours) <= 23 && parseInt(minutes) >= 0 && parseInt(minutes) <= 59;
};

const isSameDateTime = (a: Date | null, b: Date | null) =>
    a === null || b === null ? a === b : new Date(a).getTime() === new Date(b).getTime();

type DateTimeProps = {
    label: string;
    placeholder: string;
    error: boolean;
    value: Date | null;
    disabled?: boolean;
    onValueChange: (date: Date | null) => void;
};

export const DateTime = ({ error, value, onValueChange, disabled, ...props }: DateTimeProps) => {
    const [date, setDate] = useState<Date | null>(value ? new Date(value) : null);
    const [key, setKey] = useState(0);
    const timeRef = useRef<HTMLInputElement>(null);
    // The value last reported to the parent. The parent passes it back in as `value`; that echo
    // must not reset the inputs, otherwise a half-typed time (reported as null) wipes the picked
    // date and what the user is typing.
    const reportedRef = useRef<{ value: Date | null } | null>(null);
    const report = (newValue: Date | null) => {
        reportedRef.current = { value: newValue };
        onValueChange(newValue);
    };
    const handleTimeChange = () => {
        const time = timeRef.current?.value;
        if (isValidTime(time) && date) {
            const [hours, minutes] = time!.split(':');
            const newDate = new Date(date);
            newDate.setHours(parseInt(hours));
            newDate.setMinutes(parseInt(minutes));
            report(newDate);
        } else {
            report(null);
        }
    };
    const handleDateChange = (newDate: DateType) => {
        setDate(newDate);
        const time = timeRef.current?.value;
        if (newDate && isValidTime(time)) {
            const [hours, minutes] = time!.split(':');
            const combinedDate = new Date(newDate);
            combinedDate.setHours(parseInt(hours));
            combinedDate.setMinutes(parseInt(minutes));
            report(combinedDate);
        } else if (newDate) {
            report(new Date(newDate));
        } else {
            report(null);
        }
    };

    useEffect(() => {
        const reported = reportedRef.current;
        reportedRef.current = null;
        if (reported && isSameDateTime(reported.value, value)) {
            // our own change coming back, the inputs already show it
            return;
        }
        if (value) {
            const d = new Date(value);
            setDate(d);
            const hours = d.getHours().toString().padStart(2, '0');
            const minutes = d.getMinutes().toString().padStart(2, '0');
            if (timeRef.current) {
                timeRef.current.value = `${hours}:${minutes}`;
            }
        } else {
            setDate(null);
            if (timeRef.current) {
                timeRef.current.value = '';
            }
        }
        // Force re-mount of Datepicker with new defaultValue
        setKey(prev => prev + 1);
    }, [value]);
    return (
        <Stack width="100%">
            <FormLabel>{props.label}</FormLabel>
            <div className="date-time-picker">
                <Box display="flex" gap=".25rem" width="100%" marginTop="auto">
                    <Box display="flex" flexGrow="1" sx={{ '& .MuiFormControl-root, & .MuiBox-root': { minWidth: '100% !important' } }}>
                        <Datepicker
                            key={key}
                            {...props}
                            locale="de"
                            inputFormat={DATE_INPUT_FORMAT}
                            error={error}
                            defaultValue={date}
                            readOnly={false}
                            onChangeItem={(event) => handleDateChange(event)}
                            disabled={disabled}
                        />
                    </Box>
                    <input
                        ref={timeRef}
                        className={`${error && !isValidTime(timeRef.current?.value) ? 'error' : ''}`}
                        type="text"
                        inputMode="numeric"
                        placeholder="hh:mm"
                        maxLength={5}
                        size={5}
                        id={'time' + props.label.toLowerCase()}
                        name={'etoc' + props.label.toLowerCase()}
                        onChange={handleTimeChange}
                        disabled={disabled}
                    />
                </Box>
            </div>
        </Stack>
    );
};
