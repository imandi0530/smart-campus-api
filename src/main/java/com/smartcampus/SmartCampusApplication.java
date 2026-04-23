package com.smartcampus;

import com.smartcampus.resource.*;
import com.smartcampus.mapper.*;
import com.smartcampus.filter.LoggingFilter; 

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {

        Set<Class<?>> classes = new HashSet<>();

        // RESOURCES
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);
        classes.add(SensorReadingResource.class);
        classes.add(DiscoveryResource.class);

        // EXCEPTION MAPPERS
        classes.add(GenericExceptionMapper.class);
        classes.add(ResourceNotFoundExceptionMapper.class);
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);

        // LOGGING FILTER 
        classes.add(LoggingFilter.class);

        return classes;
    }
}