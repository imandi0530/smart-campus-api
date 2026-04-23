package com.smartcampus.resource;

import com.smartcampus.exception.ResourceNotFoundException;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

public class SensorReadingResource {

    private DataStore store = DataStore.getInstance();
    private String sensorId;

    // CONSTRUCTOR
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // GET READINGS
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SensorReading> getReadings() {

        Sensor sensor = store.getSensor(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor not found: " + sensorId);
        }

        return store.getReadings(sensorId);
    }

    // ADD READING
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public SensorReading addReading(SensorReading reading) {

        if (reading == null) {
            throw new BadRequestException("Reading cannot be null");
        }

        Sensor sensor = store.getSensor(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor not found: " + sensorId);
        }

        if ("MAINTENANCE".equals(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is under maintenance");
        }

        store.addReading(sensorId, reading);

        sensor.setCurrentValue(reading.getValue());

        return reading;
    }
}