package be.uantwerpen.sd.project.unitTests;

import be.uantwerpen.sd.project.model.Trip;
import be.uantwerpen.sd.project.model.builder.HolidayDirector;
import be.uantwerpen.sd.project.model.builder.TripBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

/*
 * Unit tests for HolidayDirector: it runs the building steps in the right order
 * and returns the trip made by the builder. The builder is a Mockito mock.
 */
public class HolidayDirectorUTest {
    private HolidayDirector director;
    private TripBuilder builder;

    @BeforeEach // runs again before every test
    public void setUp() {
        director = new HolidayDirector();
        builder = mock(TripBuilder.class);
    }

    // The director must run the building steps in this exact order.
    @Test
    public void construct_CallStepsInOrder() {
        director.construct(builder);
        InOrder order = inOrder(builder);
        order.verify(builder).buildDestination();
        order.verify(builder).buildAccommodation();
        order.verify(builder).buildActivities();
        order.verify(builder).build();
    }

    // The director returns exactly the trip that the builder built.
    @Test
    public void construct_ReturnsBuiltTrip_Test() {
        Trip expected = mock(Trip.class);
        when(builder.build()).thenReturn(expected);

        Trip result = director.construct(builder);

        assertSame(expected, result);
    }

}
