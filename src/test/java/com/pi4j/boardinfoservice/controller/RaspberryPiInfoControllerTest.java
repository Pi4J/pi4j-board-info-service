package com.pi4j.boardinfoservice.controller;

import com.jayway.jsonpath.JsonPath;
import com.pi4j.boardinfo.definition.BoardModel;
import com.pi4j.boardinfoservice.service.Pi4JInfoService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests the JSON output of the REST endpoints, including the custom serializers.
 * These tests catch changes in the JSON mapping, for example after a Jackson upgrade or migration.
 */
class RaspberryPiInfoControllerTest {

    private static Pi4JInfoService pi4JInfoService;
    private static RaspberryPiInfoController controller;

    @BeforeAll
    static void createController() {
        pi4JInfoService = new Pi4JInfoService();
        controller = new RaspberryPiInfoController(pi4JInfoService);
    }

    @Test
    void boardListIsNotEmptyAndHasTheExpectedFields() {
        var response = controller.getBoards();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        String json = response.getBody();
        assertNotNull(json);

        List<String> names = JsonPath.read(json, "$[*].name");
        assertFalse(names.isEmpty());
        assertFalse(names.contains(BoardModel.UNKNOWN.name()), "UNKNOWN must not be listed");
        assertEquals(names.size(), ((List<?>) JsonPath.read(json, "$[*].label")).size());
        assertEquals(names.size(), ((List<?>) JsonPath.read(json, "$[*].boardTypeName")).size());
    }

    @Test
    void boardDetailsContainTheSerializedFields() {
        var board = pi4JInfoService.getRaspberryPiBoards().stream()
                .filter(b -> b != BoardModel.UNKNOWN)
                .findFirst()
                .orElseThrow();

        var response = controller.getBoardByName(board.name());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        String json = (String) response.getBody();
        assertNotNull(json);

        assertEquals(board.getName(), JsonPath.read(json, "$.name"));
        assertEquals(board.getLabel(), JsonPath.read(json, "$.label"));
        assertEquals(board.getReleaseDate().toString(), JsonPath.read(json, "$.releaseDate"));
        assertEquals(board.getBoardCodes().size(), ((List<?>) JsonPath.read(json, "$.boardCodes")).size());
        assertNotNull(JsonPath.read(json, "$.soc"));
        assertNotNull(JsonPath.read(json, "$.cpu"));
        assertNotNull(JsonPath.read(json, "$.headerVersion"));
    }

    @Test
    void everyBoardCanBeSerialized() {
        // UNKNOWN is not listed by /board either, and it can't be serialized (the endpoint returns a 500)
        for (BoardModel board : pi4JInfoService.getRaspberryPiBoards().stream().filter(b -> b != BoardModel.UNKNOWN).toList()) {
            var response = controller.getBoardByName(board.name());
            assertEquals(HttpStatus.OK, response.getStatusCode(), "Serializing " + board.name());
        }
    }

    @Test
    void unknownBoardGivesNotFound() {
        assertEquals(HttpStatus.NOT_FOUND, controller.getBoardByName("this-board-does-not-exist").getStatusCode());
    }
}
