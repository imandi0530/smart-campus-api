package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.exception.ResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Logger;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {

    private static final Logger LOG = Logger.getLogger(RoomResource.class.getName());

    private DataStore store = DataStore.getInstance();

    @Context
    private UriInfo uriInfo;

    // GET ALL ROOMS
    @GET
    public Response getAllRooms() {

        Collection<Room> rooms = new ArrayList<>(store.getRooms().values());

        return Response.ok(rooms).build();
    }

    // CREATE ROOM
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {

        store.addRoom(room);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(room.getId())
                .build();

        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(room)
                .build();
    }

    // GET ROOM BY ID
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {

        Room room = store.getRoom(roomId);

        if (room == null) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }

        return Response.ok(room).build();
    }

    // UPDATE ROOM
    @PUT
    @Path("/{roomId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateRoom(@PathParam("roomId") String roomId, Room updatedRoom) {

        Room existingRoom = store.getRoom(roomId);

        if (existingRoom == null) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }

        existingRoom.setName(updatedRoom.getName());
        existingRoom.setCapacity(updatedRoom.getCapacity());
        existingRoom.setSensorIds(updatedRoom.getSensorIds());

        return Response.ok(existingRoom).build();
    }

    // DELETE ROOM
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {

        Room room = store.getRoom(roomId);

        if (room == null) {
            throw new ResourceNotFoundException("Room not found: " + roomId);
        }

        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                    "Room " + roomId + " still has sensors. Remove them first."
            );
        }

        store.removeRoom(roomId);

        return Response.noContent().build(); 
    }
}