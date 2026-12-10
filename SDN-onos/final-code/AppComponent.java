/*
 * Copyright 2026-present Open Networking Laboratory
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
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
package org.foo.app;

import org.apache.felix.scr.annotations.Activate;
import org.apache.felix.scr.annotations.Component;
import org.apache.felix.scr.annotations.Deactivate;
import org.apache.felix.scr.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.apache.felix.scr.annotations.Reference;
import org.apache.felix.scr.annotations.ReferenceCardinality;
import org.onosproject.net.device.DeviceService;
import org.onosproject.net.device.PortStatistics;
import org.onosproject.net.Device;
import org.onosproject.net.DeviceId;
import java.util.List;

import java.util.TimerTask;
import java.util.Timer;

/**
 * Skeletal ONOS application component.
 */
@Component(immediate = true)
public class AppComponent {

    @Reference(cardinality = ReferenceCardinality.MANDATORY_UNARY)
    protected DeviceService deviceService;

    public class PortStatsReaderTask {
        class Task extends TimerTask {
            @Override
            public void run() {
                List<PortStatistics> portStatisticsList = deviceService.getPortDeltaStatistics(device.id());
                PortStatistics portStats = portStatisticsList.get(port);
                if (portStats != null)
                    log.info("Port " + port + " on device " + device.id() + " has received " + portStats.bytesReceived() + " bytes");
            }
        }

        private long period;
        private Device device;
        private int port;
        private Timer timer = new Timer();

        public void schedule() {
            this.timer.schedule(new Task(), 0, period * 1000);
        }
    }

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final String DEVICE = "of:0000000000000002";
    private final int    PORT   = 3;
    private final int    PERIOD = 2; // Seconds
    private PortStatsReaderTask readerTask;

    @Activate
    protected void activate() {
        final Device device = deviceService.getDevice(DeviceId.deviceId(DEVICE));
        log.info("Creating stats  reader for port " + PORT + " on device " + device.id());

        readerTask = new PortStatsReaderTask();
        readerTask.period = PERIOD;
        readerTask.device = device;
        readerTask.port = PORT;
        readerTask.schedule();

        log.info("Started");
    }

    @Deactivate
    protected void deactivate() {
        readerTask.timer.cancel();
        log.info("Stopped");
    }

}
