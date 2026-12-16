package com.pi4j.boardinfoservice.controller;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import com.pi4j.boardinfo.definition.*;
import com.pi4j.boardinfo.model.HeaderPin;
import com.pi4j.boardinfoservice.service.Pi4JInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/raspberrypi")
public class RaspberryPiInfoController {

    private static final Logger logger = LoggerFactory.getLogger(RaspberryPiInfoController.class);

    private final Pi4JInfoService pi4JInfoService;
    private final ObjectMapper objectMapper;

    public RaspberryPiInfoController(Pi4JInfoService pi4JInfoService) {
        this.pi4JInfoService = pi4JInfoService;
        SimpleModule module = new SimpleModule();
        module.addSerializer(BoardModel.class, new BoardModelSerializer());
        module.addSerializer(HeaderVersion.class, new HeaderVersionSerializer());
        module.addSerializer(PiModel.class, new PiModelSerializer());
        module.addSerializer(HeaderType.class, new HeaderTypeSerializer());
        module.addSerializer(HeaderPin.class, new HeaderPinSerializer());
        module.addSerializer(Soc.class, new SocSerializer());
        module.addSerializer(Cpu.class, new CpuSerializer());
        module.addSerializer(PinFunction.class, new PinFunctionSerializer());
        module.addSerializer(InstructionSet.class, new InstructionSetSerializer());
        // Jackson 3 mappers are immutable: modules are registered on the builder
        this.objectMapper = JsonMapper.builder().addModule(module).build();
    }

    @GetMapping(path = "/board", produces = "application/json")
    public ResponseEntity<String> getBoards() {
        try {
            List<Map<String, String>> boards = new ArrayList<>();

            for (BoardModel board : pi4JInfoService.getRaspberryPiBoards().stream().filter(b -> b != BoardModel.UNKNOWN).toList()) {
                Map<String, String> boardJson = new HashMap<>();
                boardJson.put("name", board.name());
                boardJson.put("label", board.getLabel());
                boardJson.put("boardTypeName", board.getBoardType().name());
                boards.add(boardJson);
            }

            return ResponseEntity.ok().body(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(boards));
        } catch (JacksonException e) {
            logger.error("Error while parsing board model to JSON: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping(path = "/board/{name}", produces = "application/json")
    public ResponseEntity<?> getBoardByName(@PathVariable String name) {
        var board = pi4JInfoService.getRaspberryPiBoardByName(name);
        return board.map(boardModel -> {
            try {
                return ResponseEntity.ok().body(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(boardModel));
            } catch (JacksonException e) {
                logger.error("Error while parsing board model to JSON: {}", e.getMessage());
                return ResponseEntity.internalServerError().build();
            }
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    static class BoardModelSerializer extends ValueSerializer<BoardModel> {
        @Override
        public void serialize(BoardModel value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.getName());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeStringProperty("boardType", value.getBoardType().toString());
            gen.writeArrayPropertyStart("boardCodes");
            for (String code : value.getBoardCodes()) {
                gen.writeString(code);
            }
            gen.writeEndArray();

            gen.writePOJOProperty("model", value.getModel());
            gen.writePOJOProperty("headerVersion", value.getHeaderVersion());
            gen.writeStringProperty("releaseDate", value.getReleaseDate().toString());
            gen.writePOJOProperty("soc", value.getSoc());
            gen.writePOJOProperty("cpu", value.getCpu());
            gen.writeNumberProperty("numberOfCpu", value.getNumberOfCpu());
            gen.writeArrayPropertyStart("versionsProcessorSpeedInMhz");
            for (Integer speed : value.getVersionsProcessorSpeedInMhz()) {
                gen.writeNumber(speed);
            }
            gen.writeEndArray();
            gen.writeArrayPropertyStart("versionsMemoryInKb");
            for (Integer memory : value.getVersionsMemoryInKb()) {
                gen.writeNumber(memory);
            }
            gen.writeEndArray();
            gen.writeArrayPropertyStart("remarks");
            for (String remark : value.getRemarks()) {
                gen.writeString(remark);
            }
            gen.writeEndArray();
            gen.writeEndObject();
        }
    }

    static class PiModelSerializer extends ValueSerializer<PiModel> {
        @Override
        public void serialize(PiModel value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeStringProperty("description", value.getDescription());
            gen.writeEndObject();
        }
    }

    static class HeaderVersionSerializer extends ValueSerializer<HeaderVersion> {
        @Override
        public void serialize(HeaderVersion value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeStringProperty("description", value.getDescription());
            gen.writeArrayPropertyStart("headers");
            for (HeaderType header : value.getHeaderTypes()) {
                gen.writePOJO(header);
            }
            gen.writeEndArray();
            gen.writeEndObject();
        }
    }

    static class HeaderPinSerializer extends ValueSerializer<HeaderPin> {
        @Override
        public void serialize(HeaderPin value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeNumberProperty("pinNumber", value.getPinNumber());
            gen.writeStringProperty("pinType", value.getPinType().toString());
            gen.writePOJOProperty("pinFunction", value.getPinFunction());
            gen.writeStringProperty("name", value.getName());
            gen.writeStringProperty("bcmNumber", value.getBcmNumber() == null ? "" : value.getBcmNumber().toString());
            gen.writeStringProperty("wiringPinNumber", value.getWiringPiNumber() == null ? "" : value.getWiringPiNumber().toString());
            gen.writeStringProperty("remark", value.getRemark());
            gen.writeEndObject();
        }
    }

    static class HeaderTypeSerializer extends ValueSerializer<HeaderType> {
        @Override
        public void serialize(HeaderType value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeArrayPropertyStart("pins");
            for (HeaderPin pin : value.getPins()) {
                gen.writePOJO(pin);
            }
            gen.writeEndArray();
            gen.writeEndObject();
        }
    }

    static class SocSerializer extends ValueSerializer<Soc> {
        @Override
        public void serialize(Soc value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writePOJOProperty("instructionSet", value.getInstructionSet());
            gen.writeEndObject();
        }
    }

    static class CpuSerializer extends ValueSerializer<Cpu> {
        @Override
        public void serialize(Cpu value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeEndObject();
        }
    }

    static class PinFunctionSerializer extends ValueSerializer<PinFunction> {
        @Override
        public void serialize(PinFunction value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeStringProperty("description", value.getDescription());
            gen.writeEndObject();
        }
    }

    static class InstructionSetSerializer extends ValueSerializer<InstructionSet> {
        @Override
        public void serialize(InstructionSet value, JsonGenerator gen, SerializationContext serializers) {
            gen.writeStartObject();
            gen.writeStringProperty("name", value.name());
            gen.writeStringProperty("label", value.getLabel());
            gen.writeEndObject();
        }
    }
}
