package com.smartcampus.mapper;

import com.smartcampus.model.ErrorMessage;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable ex) {

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorMessage(
                        "Internal Server Error",
                        Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                        "Something went wrong"
                ))
                .build();
    }
}