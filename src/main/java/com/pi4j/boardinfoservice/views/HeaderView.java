package com.pi4j.boardinfoservice.views;

import com.pi4j.boardinfo.definition.HeaderType;
import com.pi4j.boardinfoservice.views.header.HeaderPinView;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@PageTitle("Raspberry Pi Header")
@Route(value = "header")
public class HeaderView extends VerticalLayout implements HasUrlParameter<String> {

    private Optional<HeaderType> headerType = Optional.empty();

    public HeaderView() {
        setSpacing(false);
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {
        Location location = event.getLocation();
        QueryParameters queryParameters = location.getQueryParameters();
        Map<String, List<String>> parametersMap = queryParameters.getParameters();
        if (parametersMap.isEmpty()) {
            return;
        }
        headerType = Arrays.stream(HeaderType.values())
                .filter(b -> b.name().equalsIgnoreCase(parametersMap.get("name").getFirst()))
                .findFirst();
        headerType.ifPresent(pins -> this.add(new HeaderPinView(pins)));
    }
}
