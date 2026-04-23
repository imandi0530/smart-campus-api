package com.smartcampus.mapper;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.ErrorMessage;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {

    @Override
    public Response toResponse(RoomNotEmptyException ex) {

        return Response.status(Response.Status.CONFLICT)
                .entity(new ErrorMessage(
                        "Conflict",
                        Response.Status.CONFLICT.getStatusCode(),
                        ex.getMessage()
                ))
                .build();
    }
}