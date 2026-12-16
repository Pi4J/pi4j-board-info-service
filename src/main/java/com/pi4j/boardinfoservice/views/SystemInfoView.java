package com.pi4j.boardinfoservice.views;

import com.pi4j.boardinfoservice.service.Pi4JInfoService;
import com.pi4j.boardinfoservice.service.SystemInfoService;
import com.pi4j.common.Descriptor;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.Version;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.info.BuildProperties;

import java.util.ArrayList;
import java.util.List;

@PageTitle("System Information")
@Route(value = "system-information", layout = BaseLayout.class)
public class SystemInfoView extends VerticalLayout {

    private final SystemInfoService systemInfoService;
    private final Pi4JInfoService pi4JInfoService;
    private final ObjectProvider<BuildProperties> buildProperties;
    private final List<InfoLine> infoList = new ArrayList<>();

    public SystemInfoView(@Autowired SystemInfoService systemInfoService,
                          @Autowired Pi4JInfoService pi4JInfoService,
                          ObjectProvider<BuildProperties> buildProperties) {
        this.systemInfoService = systemInfoService;
        this.pi4JInfoService = pi4JInfoService;
        this.buildProperties = buildProperties;

        setSpacing(false);

        add(new Paragraph(
                new Span("Information about the Raspberry Pi board that runs this webservice. This info is returned by the "),
                new Anchor("https://github.com/Pi4J/pi4j-v2/blob/develop/pi4j-core/src/main/java/com/pi4j/boardinfo/util/BoardInfoHelper.java", "BoardInfoHelper", AnchorTarget.BLANK),
                new Span(", which is available in the Pi4J Core library.")));

        Grid<InfoLine> grid = new Grid<>(InfoLine.class, false);
        grid.addColumn(il -> il.type().label())
                .setHeader("Type")
                .setWidth("200px")
                .setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.START);
        grid.addColumn(InfoLine::label)
                .setHeader("Label")
                .setWidth("200px")
                .setFlexGrow(0)
                .setTextAlign(ColumnTextAlign.START);
        grid.addColumn(InfoLine::info)
                .setHeader("Info")
                .setFlexGrow(1)
                .setTextAlign(ColumnTextAlign.START);
        grid.setItems(infoList);
        add(grid);

        setSizeFull();
        getStyle().set("text-align", "center");
    }

    @Override
    public void onAttach(AttachEvent event) {
        UI.getCurrent().access(() -> {
            var board = systemInfoService.getDetectedBoard();
            infoList.add(new InfoLine(InfoLineType.BOARD, "Name", board.getBoardModel().getName()));
            infoList.add(new InfoLine(InfoLineType.BOARD, "Description", board.getBoardModel().getLabel()));
            infoList.add(new InfoLine(InfoLineType.BOARD, "Model", board.getBoardModel().getModel().getLabel()));
            infoList.add(new InfoLine(InfoLineType.BOARD, "SOC", board.getBoardModel().getSoc()));
            infoList.add(new InfoLine(InfoLineType.BOARD, "CPU", board.getBoardModel().getCpu()));
            infoList.add(new InfoLine(InfoLineType.BOARD, "Codes", String.join(", ", board.getBoardModel().getBoardCodes())));
            infoList.add(new InfoLine(InfoLineType.OS, "Name", board.getOperatingSystem().getName()));
            infoList.add(new InfoLine(InfoLineType.OS, "Architecture", board.getOperatingSystem().getArchitecture()));
            infoList.add(new InfoLine(InfoLineType.OS, "Version", board.getOperatingSystem().getVersion()));
            infoList.add(new InfoLine(InfoLineType.JAVA, "Version", board.getJavaInfo().getVersion()));
            infoList.add(new InfoLine(InfoLineType.JAVA, "Runtime", board.getJavaInfo().getRuntime()));
            infoList.add(new InfoLine(InfoLineType.JAVA, "Vendor", board.getJavaInfo().getVendor()));
            infoList.add(new InfoLine(InfoLineType.JAVA, "Vendor Version", board.getJavaInfo().getVendorVersion()));

            var build = buildProperties.getIfAvailable();
            if (build != null) {
                infoList.add(new InfoLine(InfoLineType.APPLICATION, "Name", build.getName()));
                infoList.add(new InfoLine(InfoLineType.APPLICATION, "Version", build.getVersion()));
                infoList.add(new InfoLine(InfoLineType.APPLICATION, "Built", build.getTime()));
            } else {
                infoList.add(new InfoLine(InfoLineType.APPLICATION, "Version", "unknown (no build info, run via the Maven build)"));
            }
            infoList.add(new InfoLine(InfoLineType.FRAMEWORKS, "Spring Boot", SpringBootVersion.getVersion()));
            infoList.add(new InfoLine(InfoLineType.FRAMEWORKS, "Vaadin", Version.getFullVersion()));
            if (build != null) {
                infoList.add(new InfoLine(InfoLineType.FRAMEWORKS, "Pi4J", build.get("pi4j.version")));
                infoList.add(new InfoLine(InfoLineType.FRAMEWORKS, "springdoc", build.get("springdoc.version")));
            }

            var memory = systemInfoService.getJvmMemory();
            infoList.add(new InfoLine(InfoLineType.JVM_MEMORY, "Free (MB)", memory.getFreeInMb()));
            infoList.add(new InfoLine(InfoLineType.JVM_MEMORY, "Max (MB)", memory.getMaxInMb()));
            infoList.add(new InfoLine(InfoLineType.JVM_MEMORY, "Total (MB)", memory.getTotalInMb()));
            infoList.add(new InfoLine(InfoLineType.JVM_MEMORY, "Used (MB)", memory.getUsedInMb()));

            var readingIfAvailable = systemInfoService.getBoardReading();
            if (readingIfAvailable.isPresent()) {
                var reading = readingIfAvailable.get();
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Board code", reading.getBoardCode()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Board version code", reading.getBoardVersionCode()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Uptime", reading.getUptimeInfo()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Memory", reading.getMemory()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Temperature", reading.getTemperature()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Temperature (°C)", reading.getTemperatureInCelsius()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Temperature (°F)", reading.getTemperatureInFahrenheit()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Volt", reading.getVolt()));
                infoList.add(new InfoLine(InfoLineType.BOARD_READING, "Volt (value)", reading.getVoltValue()));
            }

            var pi4j = pi4JInfoService.getPi4JContext();
            infoList.add(new InfoLine(InfoLineType.PI4J_CONTEXT, "Registry", getDescriptor(pi4j.registry().describe())));
            infoList.add(new InfoLine(InfoLineType.PI4J_CONTEXT, "Platforms", getDescriptor(pi4j.platforms().describe())));
            infoList.add(new InfoLine(InfoLineType.PI4J_CONTEXT, "Providers", getDescriptor(pi4j.providers().describe())));
            infoList.add(new InfoLine(InfoLineType.PI4J_CONTEXT, "Properties", getDescriptor(pi4j.properties().describe())));
        });
    }

    private String getDescriptor(Descriptor descriptor) {
        return descriptor.category() + ", " + descriptor.name() + ", " + descriptor.quantity() + ", " + descriptor.type();
    }

    private enum InfoLineType {
        BOARD("Board"),
        OS("Operating System"),
        JAVA("Java"),
        APPLICATION("Application"),
        FRAMEWORKS("Frameworks"),
        JVM_MEMORY("JVM Memory"),
        BOARD_READING("Board Reading"),
        PI4J_CONTEXT("Pi4J Context");

        private final String label;

        InfoLineType(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private record InfoLine(InfoLineType type, String label, Object info) {
    }
}
