/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.screenrecording;

import io.appium.java_client.remote.Response;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.appium.java_client.MobileCommand.START_RECORDING_SCREEN;
import static io.appium.java_client.MobileCommand.STOP_RECORDING_SCREEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CanRecordScreenTest {

    private static CanRecordScreen stubRecorder(String expectedCommand, Response response) {
        return new CanRecordScreen() {
            @Override
            public Response execute(String driverCommand, Map<String, ?> parameters) {
                throw new AssertionError("Unexpected parameterized command: " + driverCommand);
            }

            @Override
            public Response execute(String driverCommand) {
                assertEquals(expectedCommand, driverCommand);
                return response;
            }
        };
    }

    @Test
    void noArgStartAndStopHandleNullResponses() {
        Response nullValueResponse = new Response();
        nullValueResponse.setValue(null);

        assertNull(stubRecorder(START_RECORDING_SCREEN, nullValueResponse).startRecordingScreen());
        assertNull(stubRecorder(START_RECORDING_SCREEN, null).startRecordingScreen());
        assertNull(stubRecorder(STOP_RECORDING_SCREEN, nullValueResponse).stopRecordingScreen());
        assertNull(stubRecorder(STOP_RECORDING_SCREEN, null).stopRecordingScreen());
    }

    @Test
    void noArgStartAndStopReturnStringValue() {
        Response startResponse = new Response();
        startResponse.setValue("");
        Response stopResponse = new Response();
        stopResponse.setValue("YmFzZTY0");

        assertEquals("", stubRecorder(START_RECORDING_SCREEN, startResponse).startRecordingScreen());
        assertEquals("YmFzZTY0", stubRecorder(STOP_RECORDING_SCREEN, stopResponse).stopRecordingScreen());
    }
}
