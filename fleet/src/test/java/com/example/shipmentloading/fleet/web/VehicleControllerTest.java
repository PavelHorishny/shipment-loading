package com.example.shipmentloading.fleet.web;

import com.example.shipmentloading.fleet.application.PageQuery;
import com.example.shipmentloading.fleet.application.PageResult;
import com.example.shipmentloading.fleet.application.RegisterVehicleCommand;
import com.example.shipmentloading.fleet.application.VehicleService;
import com.example.shipmentloading.fleet.application.exceptions.VehicleAlreadyExistsException;
import com.example.shipmentloading.fleet.application.exceptions.VehicleNotFoundException;
import com.example.shipmentloading.fleet.domain.Equipment;
import com.example.shipmentloading.fleet.domain.RegistrationNumber;
import com.example.shipmentloading.fleet.domain.Vehicle;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.example.shipmentloading.fleet.fixtures.VehicleFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VehicleController.class)
@Import(VehicleWebMapperImpl.class)
class VehicleControllerTest {

    private static final String URL = "/api/v1/vehicles";

    private static final String VALID_REQUEST = """
            {
              "registrationNumber": "wx 12345",
              "lengthCm": 600,
              "widthCm": 240,
              "heightCm": 250,
              "maxPayloadKg": 3500,
              "equipment": ["TAIL_LIFT"],
              "homeBranchId": "WAW-1"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;



    @Test
    void shouldRegisterVehicle() throws Exception {
        Vehicle vehicle = aVehicle();
        when(vehicleService.register(any())).thenReturn(vehicle);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/" + vehicle.getId()))
                .andExpect(jsonPath("$.id").value(vehicle.getId().toString()))
                .andExpect(jsonPath("$.registrationNumber").value("WX12345"))
                .andExpect(jsonPath("$.volumeCm3").value(36000000))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void shouldPassMappedCommandToService() throws Exception {
        when(vehicleService.register(any())).thenReturn(aVehicle());

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated());

        ArgumentCaptor<RegisterVehicleCommand> captor = ArgumentCaptor.forClass(RegisterVehicleCommand.class);
        verify(vehicleService).register(captor.capture());

        RegisterVehicleCommand command = captor.getValue();
        assertEquals("WX12345", command.registrationNumber().value());
        assertEquals(600, command.cargoSpace().lengthCm());
        assertEquals(240, command.cargoSpace().widthCm());
        assertEquals(Set.of(Equipment.TAIL_LIFT), command.equipment());
        assertEquals("WAW-1", command.homeBranchId());
    }

    @Test
    void shouldReturn400WhenPayloadIsZero() throws Exception {
        String request = VALID_REQUEST.replace("3500", "0");

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));

        verifyNoInteractions(vehicleService);
    }

    @Test
    void shouldReturn409WhenVehicleAlreadyExists() throws Exception {
        when(vehicleService.register(any()))
                .thenThrow(new VehicleAlreadyExistsException(new RegistrationNumber("WX12345")));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VEHICLE_ALREADY_EXISTS"));
    }

    @Test
    void shouldReturn400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @Test
    void shouldReturnVehicleById() throws Exception {
        Vehicle vehicle = aVehicle();
        when(vehicleService.getById(vehicle.getId())).thenReturn(vehicle);

        mockMvc.perform(get(URL + "/" + vehicle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value(DEFAULT_REGISTRATION));
    }

    @Test
    void shouldReturn404WhenVehicleNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(vehicleService.getById(id)).thenThrow(new VehicleNotFoundException(id));

        mockMvc.perform(get(URL + "/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    void shouldReturn400WhenIdIsNotUuid() throws Exception {
        mockMvc.perform(get(URL + "/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }


    @Test
    void shouldReturnRequestedPage() throws Exception {
        PageResult<Vehicle> result = new PageResult<>(List.of(aVehicleWithRegistration("WX00003")), 1, 2, 5);
        when(vehicleService.getAll(new PageQuery(1, 2))).thenReturn(result);

        mockMvc.perform(get(URL).param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].registrationNumber").value("WX00003"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void shouldUseDefaultPagination() throws Exception {
        when(vehicleService.getAll(any())).thenReturn(new PageResult<>(List.of(), 0, 20, 0));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk());

        verify(vehicleService).getAll(new PageQuery(0, 20));
    }

    @Test
    void shouldReturn400WhenPageSizeTooBig() throws Exception {
        mockMvc.perform(get(URL).param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));

        verifyNoInteractions(vehicleService);
    }
}