# Software-Defined Networking with ONOS

## 1. Introduction

In this lab, you will complete a set of exercises designed to explain the main concepts of the ONOS network operating system and understand how to use its basic features.

**The complete environment for this lab is already set up in the "_Onos_" CrownLabs VM.**

## 2. Setup

### Setup ONOS the cluster

Click on the "Setup ONOS Cluster" icon on your desktop and wait for all controllers to start. If ONOS was already running in the background, it will reset the controller cluster to its initial state. When ready, you should see the ONOS CLI:

![Terminal window of the ready ONOS CLI](img/ONOS-CLI.png)

Once the control plane is up, you can launch multiple instances of the ONOS CLIs by double-clicking the "ONOS CLI" icon on the desktop, if needed.

### Launch the ONOS GUI

Onos has a web-based GUI which you can launch by clicking the "ONOS GUI" icon on the desktop. The default login credentials are:
- user: "onos"
- password: "rocks"

You will notice that the dashboard shows three controller instances and no data plane devices:

![ONOS GUI right after launching the control plane](img/ONOS%20GUI%20-%20empty.png)

### Start a virtual network

During this laboratory activity, we will be using the same leaf&spine physical topology throughout all the exercises. The network is comprised of two spine switches and four leaf switches with five hosts connected to each leaf, and is implemented via [mininet](https://mininet.org/) out of a virtual network made up of Open vSwitch instances as data plane devices, and Linux "containers" as end hosts (mininet only isolates the network domain via network namespaces, therefore it's technically incorrect to call them containers).

To start it, simply double-click the "Spine Leaf Topology" icon on the desktop (other example topologies are included but will not be used during this lab).

You will see the devices section of the web ONOS dashboard populate in real time, as the OVS instances boot up. The network will persist together with the mininet terminal and prompt: exit it and the network will also be terminated.

![ONOS GUI with the initial leaf&spine network](img/ONOS%20GUI%20-%20leaf-spine.png)

In the figure above, the device view was rearranged to generate the familiar leaf&spine representation.
You can press the  **L key** to cycle between friendly labels, device ids, and no labels. Use the **H key** to toggle between showing and hiding hosts. Finally, **Shift+L** cycles between the available host labels.

Each device in an ONOS network is assigned to one specific controller node. In the example above the distribution is 1-4-1 between the three controller replicas (top-left corner of the dashboard); device color reflects this assignment. To automatically re-balance the devices, hit the **E key**.

## 3. Basic ONOS CLI Commands

You can find an exhaustive list of available ONOS CLI commands by running:
```
onos> help onos
```

Append `-help` to any command to get more information about it. CLI auto-completion is also available for most commands, and greatly simplifies interacting with the ONOS command-line interface.

#### `devices` command

Onos has a convenient command to list the devices currently known in the system:
```
onos> devices
id=of:0000000000000001, available=true, local-status=connected 26m57s ago, role=MASTER, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=1, driver=ovs, channelId=172.17.0.1:52740,
    locType=none, managementAddress=172.17.0.1, name=Spine-1, protocol=OF_13
id=of:0000000000000002, available=true, local-status=connected 26m57s ago, role=MASTER, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=2, driver=ovs, channelId=172.17.0.1:57394,
    locType=none, managementAddress=172.17.0.1, name=Spine-2, protocol=OF_13
id=of:000000000000000b, available=true, local-status=connected 26m57s ago, role=STANDBY, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=b, driver=ovs, channelId=172.17.0.1:52734,
    locType=none, managementAddress=172.17.0.1, name=Leaf-1, protocol=OF_13
id=of:000000000000000c, available=true, local-status=connected 26m57s ago, role=STANDBY, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=c, driver=ovs, channelId=172.17.0.1:52754,
    locType=none, managementAddress=172.17.0.1, name=Leaf-2, protocol=OF_13
id=of:000000000000000d, available=true, local-status=connected 26m57s ago, role=STANDBY, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=d, driver=ovs, channelId=172.17.0.1:36568,
    locType=none, managementAddress=172.17.0.1, name=Leaf-3, protocol=OF_13
id=of:000000000000000e, available=true, local-status=connected 26m57s ago, role=STANDBY, type=SWITCH,
    mfr=Nicira, Inc., hw=Open vSwitch, sw=2.5.5, serial=None, chassis=e, driver=ovs, channelId=172.17.0.1:52746,
    locType=none, managementAddress=172.17.0.1, name=Leaf-4, protocol=OF_13
```

Each device features an `id` and a boolean `available` attribute that indicates whether the device is currently up. The device type and its relationship with this ONOS instance are also exposed, along with other various attributes.

#### `links` command

Similarly, the `links` command is used to list all the links detected by ONOS:
```
onos> links
src=of:0000000000000001/1, dst=of:000000000000000b/1, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000001/2, dst=of:000000000000000c/1, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000001/3, dst=of:000000000000000d/1, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000001/4, dst=of:000000000000000e/1, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000002/1, dst=of:000000000000000b/2, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000002/2, dst=of:000000000000000c/2, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000002/3, dst=of:000000000000000d/2, type=DIRECT, state=ACTIVE, expected=false
src=of:0000000000000002/4, dst=of:000000000000000e/2, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000b/1, dst=of:0000000000000001/1, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000b/2, dst=of:0000000000000002/1, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000c/1, dst=of:0000000000000001/2, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000c/2, dst=of:0000000000000002/2, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000d/1, dst=of:0000000000000001/3, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000d/2, dst=of:0000000000000002/3, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000e/1, dst=of:0000000000000001/4, type=DIRECT, state=ACTIVE, expected=false
src=of:000000000000000e/2, dst=of:0000000000000002/4, type=DIRECT, state=ACTIVE, expected=false
```

Reported links are formatted by source device-port pair to destination device-port pair. The `type` field indicates whether the link is a direct connection between two devices or not.

#### `hosts` command

ONOS can also list the end-devices currently present in the system with the `hosts` command:
```
onos> hosts
id=00:00:00:00:00:01/None, mac=00:00:00:00:00:01, locations=[of:000000000000000b/3], vlan=None, ip(s)=[10.0.0.1],
    innerVlan=None, outerTPID=unknown, provider=of:org.onosproject.provider.host, configured=false
id=00:00:00:00:00:02/None, mac=00:00:00:00:00:02, locations=[of:000000000000000b/4], vlan=None, ip(s)=[10.0.0.2],
    innerVlan=None, outerTPID=unknown, provider=of:org.onosproject.provider.host, configured=false
id=00:00:00:00:00:03/None, mac=00:00:00:00:00:03, locations=[of:000000000000000b/5], vlan=None, ip(s)=[10.0.0.3],
    innerVlan=None, outerTPID=unknown, provider=of:org.onosproject.provider.host, configured=false
id=00:00:00:00:00:04/None, mac=00:00:00:00:00:04, locations=[of:000000000000000b/6], vlan=None, ip(s)=[10.0.0.4],
    innerVlan=None, outerTPID=unknown, provider=of:org.onosproject.provider.host, configured=false
id=00:00:00:00:00:05/None, mac=00:00:00:00:00:05, locations=[of:000000000000000b/7], vlan=None, ip(s)=[10.0.0.5],
    innerVlan=None, outerTPID=unknown, provider=of:org.onosproject.provider.host, configured=false
...
```

Note that the `locations` array would contain more than one value in case the same host is reachable via multiple paths.

#### `paths` command

Given a network topology, ONOS can compute all the shortest (minimum cost) paths between any two nodes. This is especially useful for user-created applications to obtain path information for either flow installation or some other use. The `paths` command takes two arguments, both of which are device identifiers. For example:
```
onos> paths of:000000000000000e of:000000000000000b
of:000000000000000e/1-of:0000000000000001/4==>of:0000000000000001/1-of:000000000000000b/1; cost=2.0
of:000000000000000e/2-of:0000000000000002/4==>of:0000000000000002/1-of:000000000000000b/2; cost=2.0
```

#### Logger

You can monitor applications running on ONOS through the system logger, by typing:
```
onos> log:tail
```

## 4. Running Built-In Applications

In this exercise, we are going to use a sample app called "_Reactive Forwarding_". It comes with any ONOS deployment, and simply installs data plane flows _in response_ (a.k.a., in reaction) to _miss_ packets that devices (in our case, OpenFlow switches) generate upon receiving a packet that doesn't match any installed rule.

First, let's check that hosts _cannot_ in fact communicate on a clean ONOS network. On the mininet prompt, type the following to start an ICMP ping between hosts `h11` and `h41`:
```
mininet> h11 ping h41
PING 10.0.0.16 (10.0.0.16) 56(84) bytes of data.
^C
--- 10.0.0.16 ping statistics ---
6 packets transmitted, 0 received, 100% packet loss, time 4999ms
```

Expectedly, the ping fails. With no admin intervention, in fact, a clean ONOS network installs no forwarding rules on the data plane, and the _Reactive Forwarding_ application is not enabled by default (to see which apps are currently active, use the `apps -a -s` command).

Let's now try activating the _Reactive Forwarding_ application:
```
onos> app activate org.onosproject.fwd
Activated org.onosproject.fwd
```

Then, in the mininet terminal, run the ping again:
```
mininet> h11 ping h41
PING 10.0.0.16 (10.0.0.16) 56(84) bytes of data.
64 bytes from 10.0.0.16: icmp_seq=1 ttl=64 time=45.5 ms
64 bytes from 10.0.0.16: icmp_seq=2 ttl=64 time=0.498 ms
64 bytes from 10.0.0.16: icmp_seq=3 ttl=64 time=0.041 ms
64 bytes from 10.0.0.16: icmp_seq=4 ttl=64 time=0.076 ms
^C
--- 10.0.0.16 ping statistics ---
4 packets transmitted, 4 received, 0% packet loss, time 2999ms
rtt min/avg/max/mdev = 0.041/11.536/45.531/19.627 ms
```
This time, the traffic is successfully arrives at the destination.

You can check which flows have been installed by the _Reactive Forwarding_ application through the `flows` command:
```
onos> flows -s
```

Let's now deactivate the `fwd` application:
```
onos> app deactivate fwd
```
(Note that you can omit the `org.onosproject` prefix from the full qualifier)

The ping has now stopped. This is because, prior to exiting, the _Reactive Forwarding_ application uninstalls any flows that it had previously installed.

## 5. Intents

An _Intent_ is an immutable model object that describes an application's request to the ONOS core to alter the behavior of the network. For example, an _Intent_ can express the request to open a path between devices.

One major advantage of using intents over simply installing the equivalent set of flows to program your network, is that _Intents_ actively track the state of the network and reconfigure themselves in order to satisfy the original intention. For example, if a link was to go down, the _Intent_ framework would reroute the underlying flows onto an alternative path, if one is available. Otherwise, the _Intent_ would enter the _Failed_ state and remain there until the conditions change (a path becomes available).

Ensure that the _Reactive Forwarding_ application is not active, then, let's add a host connectivity _Intent_ for some two end-station hosts.
```
onos> add-host-intent 00:00:00:00:00:01/None 00:00:00:00:00:10/None
Host to Host intent submitted:
HostToHostIntent{id=0x0, key=0x0, appId=DefaultApplicationId{id=2, name=org.onosproject.cli}, priority=100,
    resources=[00:00:00:00:00:01/None, 00:00:00:00:00:10/None], selector=DefaultTrafficSelector{criteria=[]},
    treatment=DefaultTrafficTreatment{immediate=[NOACTION], deferred=[], transition=None, meter=[],
    cleared=false, StatTrigger=null, metadata=null}, constraints=[LinkTypeConstraint{inclusive=false,
    types=[OPTICAL]}], resourceGroup=null, one=00:00:00:00:00:01/None, two=00:00:00:00:00:10/None}
```

This command will provision a path between _10.0.0.1_ (`h11`) and _ 10.0.0.16_ (`h41`). You can check the intent state with:
```
onos> intents
Id: 0x0
State: INSTALLED
Key: 0x0
Intent type: HostToHostIntent
Application Id: org.onosproject.cli
Leader Id: 172.17.0.7
Resources: [00:00:00:00:00:01/None, 00:00:00:00:00:10/None]
Treatment: [NOACTION]
Constraints: [LinkTypeConstraint{inclusive=false, types=[OPTICAL]}]
Source host: 00:00:00:00:00:01/None
Destination host: 00:00:00:00:00:10/None
```

Intents can also be visualized in the dashboard by selecting the Leaf-1 node and pressing the **V key**. This shows paths provisioned by Intents that pass through the selected node. You should see something like this:

![ONOS GUI with the host connection intent](img/ONOS%20GUI%20-%20intent.png)

Please note that in your case ONOS might have decided to route the traffic through Spine-2 (both paths cost the same, so ONOS is free to pick either one).

Let's now see what happens if we sever the link between Spine-1 (`s1`) and Leaf-1 (`s11`). Again, you might have to sever a different link in your specific network!
```
mininet> link s1 s11 down
```

The GUI will show the link disappearing. Re-selecting Leaf-1 will then prompt the visualization to udpate, showing that the intent will have picked the other available path. Meanwhile, the ping between `h11` and `h41` continues to work.

How does this work? Well, then we tore down the link between `s1` and `s11`, ONOS detected this change and informed all components listening to topology events about it. The intent service is one such component, and its callback is setup to repair any affected intents by provisioning the same connectivity using an alternative path.

## 6. Template Application

You are now going to generate an ONOS template application using the `onos-create-app` tool. This tool relies on the Maven archetypes to generate a base ONOS application, as well as several different variants that add CLI commands, REST API endpoints, and a few means of extending the GUI dashboard.

### Generate a new base ONOS application project

Because the tool uses Maven archetypes, we first need to indicate what version of the ONOS API we would like to build our application against. To do this, simply export the `ONOS_POM_VERSION` environment variable to the desired ONOS version as follows (in a new terminal):
```
$ export ONOS_POM_VERSION=1.9.0
```

We can now generate a basic skeleton ONOS application project that can be built and deployed on our ONOS network. When creating the base project, we have to specify the Maven `groupId`, `artifactId`, and version. These are necessary for locating the application in the Maven coordinate space. Additionally, we will also specify the Java package name where the generated code will be located. Run the following command:
```
$ onos-create-app app org.foo foo-app 1.0-SNAPSHOT org.foo.app
```

Confirm the properties by pressing "y", and the new project will be generated.

### Comple, install, and activate your new ONOS application

Build your new ONOS app by navigating into the project root directory and invoking Maven as follows:
```
$ cd foo-app
mvn clean install
```

To install the application onto a running ONOS instance or cluster, you can use the `onos-app` tool as shown in the following example. Note that by using `install!` (with the exclamation mark) the application will be activated immediately after being installed:
```
$ onos-app 172.17.0.5 install! target/foo-app-1.0-SNAPSHOT.oar
```

From the onos console, you should be able to see that the application has been installed and activated:
```
onos> apps -s -a
...
* 185 org.foo.app                          1.0.SNAPSHOT Foo App
```

You can now use the generated skeleton project as a base for adding your own custom code. Specifically, the core of the application lives in `src/main/java/org/foo/app/AppComponent.java`.

#### `activate` and `deactivate` methods

The `AppComponent` class features the `activate()` and `deactivate()` methods, which are invoked respectively at the start and end of the ONOS app life-cycle. By default, they only perform a print on the ONOS log (which is accessible via the `log:tail` command). In order to personalize the behavior of your application, you can start modifying the content of these methods.

## 7. Custom Application — Port Statistics

In this last exercise, we are going to develop a simple application to fetch port statistics from the network devices.

#### Device service

ONOS exposes different services to poke into and get data. In this example, we are going to exploit the `DeviceService`. This service abstracts devices attached to ONOS, irrespective of the specific southbound interface that is used to communciate with each device.

Services are automatically injected into our application on declaration. To get a reference to the `DeviceService`, we need to declare it as a field in our `AppComponent` class:
```
@Reference(cardinality = ReferenceCardinality.MANDATORY_UNARY)
protected DeviceService deviceService;
```

Additionally, add all the needed imports at the beginning of the file:
```
import org.apache.felix.scr.annotations.Reference;
import org.apache.felix.scr.annotations.ReferenceCardinality;
import org.onosproject.net.device.DeviceService;
import org.onosproject.net.device.PortStatistics;
import org.onosproject.net.Device;
import org.onosproject.net.DeviceId;
import java.util.List;
```

You can now use the imported service to fetch the list of devices. For instance, let's add the following code inside the `activate` method:
```
Iterable<Device> devices = deviceService.getDevices();
for (Device device : devices)
    log.info("## device " + device.id());
```

Now rebuild and reinstall the application with:
```
$ mvn clean install -DskipTests
$ onos-app 172.17.0.5 reinstall! target/foo-app-1.0-SNAPSHOT.oar
```

Notice:
1. The `-DskipTests` flag in the build command. This is necessary because the default template runs generated tests (in `src/test/java/org/foo/app/AppComponentTest.java`) where the `@Reference DeviceService` is not populated (it is usually provided by the ONOS runtime), thus throwing a `NullPointerException` on first use. The _correct_ solution would be to build a stub to the `DeviceService`, but this shortcut will suffice for the lab. Alternatively, you can simply delete the `test/` folder;
2. The `reinstall!` in the `onos-app` command. This allows the application to be installed even though it's already deployed.

Now check the output:
```
onos> log:tail
...
2026-12-10 [...] | INFO [...] | AppComponent [...] | Started
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:000000000000000c
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:000000000000000d
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:000000000000000b
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:000000000000000e
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:0000000000000001
2026-12-10 [...] | INFO [...] | AppComponent [...] | ## device of:0000000000000002
...
```

#### Access port statistics

The `DeviceService` offers two versions of the statistics API, namely `PortStatistics` and `PortDeltaStatistics`. Data retrieved through the latter is bounded to the delta between two probe intervals. Let's now use the `getPortStatistics()` method to fetch data for each device in the network, by adding the following code to the `activate` method:
```
for (Device device : devices) {
    log.info("## device " + device.id());
    List<PortStatistics> portStatisticsList = deviceService.getPortStatistics(device.id());
    for (PortStatistics portStats : portStatisticsList) {
        if (portStats != null)
            log.info("### Port " + portStats.port() + " has received " + portStats.bytesReceived() + " bytes");
    }
}
```

Rebuild and reinstall the application. You should be able to see in the log messages like the following:
```
onos> log:tail
...
2026-12-10 [...] | INFO [...] | AppComponent [...] | ### Port 3 has received 1592 bytes
...
```

#### Schedule tasks

This first implementation is pretty rudimentary. Let's now improve it by automating the process through a `Task` definition. Declare the following class inside the `AppComponent` class:
```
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
```

Also include these additional imports:
```
import java.util.TimerTask;
import java.util.Timer;
```

This code allows the application to schedule a periodic check of the amount of bytes received by a particular port on a given device, also specifying the desired period. You can then invoke it within the `activate` method (and removing the previous sample code):
```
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
```

This way, when the application is activated, a periodic reader task is scheduled to be executed every PERIOD seconds.

Additionally, modify the `deactivate` method to cancel the task when the application is deactivated:
```
@Deactivate
protected void deactivate() {
    readerTask.timer.cancel();
    log.info("Stopped");
}
```

Finally, let's add the necessary constant declarations in the app's main class referencing the specific device and port we want to monitor:
```
private final String DEVICE = "of:0000000000000002";
private final int    PORT   = 3;
private final int    PERIOD = 2; // Seconds

private PortStatsReaderTask readerTask;
```

**NOTE**: Although ONOS supports runtime configuration of deployed applications, for the purpose of this lab we will just declare the desired device and port statically.

Finally, rebuild and reinstall the application, then check the output in the log. You will see that, every two seconds, our app reports the byte-amount of traffic received on the specified port.

You can find the complete application code in [final-code/AppComponent.java](final-code/AppComponent.java)

#### Playing around

While monitoring the traffic with your new app, you can try to perform some network operation and check how the output is influenced. For instance, you can generate some traffic between two hosts by using the iperf tool:
```
mininet> bgIperf h11 h41
```

Check the GUI to find out which path is involved in the data transfer, and see how the number of bytes reported from your application is influenced. Note also that the ONOS dashboard already provides basic monitoring features such as port statistics: simply click on the device you want to monitor, then select, on the right menu, the item "_Show port view for this device_". Toggle the delta statistics and compare the values with those returned by your application.

Finally, we recommend you to further explore the GUI to get familiar with its functionalities. You can pull up the GUI's cheat sheet at any time by pressing the **Forward slash key (/)**, and get an overlay that looks like this:

![ONOS GUI help overlay](img/ONOS%20GUI%20-%20help%20overlay.png)
