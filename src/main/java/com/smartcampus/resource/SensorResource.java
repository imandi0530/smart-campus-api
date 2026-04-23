package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.ResourceNotFoundException;
import com.smartcampus.model.Sensor;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.*;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private DataStore store = DataStore.getInstance();

    // GET ALL  and FILTER
    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {

        Collection<Sensor> sensors = store.getSensors().values();

        if (type == null) return sensors;

        List<Sensor> filtered = new ArrayList<>();

        for (Sensor s : sensors) {
            if (s.getType().equalsIgnoreCase(type)) {
                filtered.add(s);
            }
        }

        return filtered;
    }
    
    @GET
    @Path("/test-500")
    public String test500() {
        throw new RuntimeException("Forced error for testing");
    }


    // CREATE SENSOR
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Sensor createSensor(Sensor sensor) {

        if (store.getRoom(sensor.getRoomId()) == null) {
            throw new LinkedResourceNotFoundException(
                    "Room not found: " + sensor.getRoomId()
            );
        }

        store.addSensor(sensor);

        return sensor;
    }

    // GET BY ID
    @GET
    @Path("/{sensorId}")
    public Sensor getSensor(@PathParam("sensorId") String sensorId) {

        Sensor sensor = store.getSensor(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException(
                    "Sensor not found: " + sensorId
            );
        }

        return sensor;
    }

    // DELETE
    @DELETE
    @Path("/{sensorId}")
    public void deleteSensor(@PathParam("sensorId") String sensorId) {

        Sensor sensor = store.getSensor(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException(
                    "Sensor not found: " + sensorId
            );
        }

        store.removeSensor(sensorId);
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
    return new SensorReadingResource(sensorId);
    }
    
    
}