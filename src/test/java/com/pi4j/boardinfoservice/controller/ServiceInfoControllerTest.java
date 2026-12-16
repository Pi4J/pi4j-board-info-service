package com.pi4j.boardinfoservice.controller;

import com.pi4j.boardinfoservice.service.SystemInfoService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ServiceInfoControllerTest {

    private final ServiceInfoController controller = new ServiceInfoController(new SystemInfoService());

    @Test
    void detectedBoardHasJavaAndOsInfo() {
        var board = controller.getDetectedBoard();

        assertNotNull(board.getBoardModel());
        assertNotNull(board.getOperatingSystem());
        assertNotNull(board.getJavaInfo().getVersion());
    }

    @Test
    void memoryIsReported() {
        var memory = controller.getMemory();

        assertNotNull(memory);
        assertNotNull(memory.getMaxInMb());
    }

    @Test
    void boardReadingsDoNotThrowWhenNotRunningOnARaspberryPi() {
        assertNotNull(controller.getBoardReadings());
    }
}
