package com.pi4j.boardinfoservice.service;

import com.pi4j.boardinfo.definition.BoardModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Pi4JInfoServiceTest {

    private static Pi4JInfoService service;

    @BeforeAll
    static void createService() {
        service = new Pi4JInfoService();
    }

    @Test
    void returnsAllBoards() {
        assertFalse(service.getRaspberryPiBoards().isEmpty());
    }

    @Test
    void findsBoardByNameIgnoringCase() {
        var board = service.getRaspberryPiBoards().stream()
                .filter(b -> b != BoardModel.UNKNOWN)
                .findFirst()
                .orElseThrow();

        var found = service.getRaspberryPiBoardByName(board.name().toLowerCase());

        assertTrue(found.isPresent());
        assertEquals(board, found.get());
    }

    @Test
    void unknownBoardNameGivesEmptyResult() {
        assertTrue(service.getRaspberryPiBoardByName("this-board-does-not-exist").isEmpty());
    }

    @Test
    void unknownHeaderNameGivesEmptyResult() {
        assertTrue(service.getRaspberryPiHeaderByName("this-header-does-not-exist").isEmpty());
    }
}
