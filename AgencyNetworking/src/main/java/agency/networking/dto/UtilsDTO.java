package agency.networking.dto;

import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.networking.dto.OfficePersonDTO;
import agency.networking.dto.ReservationDTO;

import java.util.ArrayList;
import java.util.List;

public class UtilsDTO {

    // Converting model objects in DTO

    public static OfficePersonDTO getOfficePersonDTO(OfficePerson officePerson) {
        if  (officePerson == null) return null;
        return new OfficePersonDTO(
                officePerson.getId(),
                officePerson.getUsername(),
                officePerson.getPassword()
        );
    }

    public static TripDTO getTripDTO(Trip trip) {
        if  (trip == null) return null;
        return new TripDTO(
                trip.getId(),
                trip.getDestination(),
                trip.getAvailableSeats(),
                trip.getStartDate(),
                trip.getStartTime()
        );
    }

    public static ReservationDTO getReservationDTO(Reservation reservation) {
        if  (reservation == null) return null;
        return new ReservationDTO(
                reservation.getId(),
                reservation.getTripId(),
                reservation.getNumeClient(),
                reservation.getNumSeats()

        );
    }

    // Converting from DTO to model objects

    public static OfficePerson getOfficePerson(OfficePersonDTO dto) {
        if (dto == null) return null;
        return new OfficePerson(
                dto.getId(),
                dto.getUsername(),
                dto.getPassword()
        );
    }

    public static Trip getTrip(TripDTO dto) {
        if (dto == null) return null;
        return new Trip(
                dto.getId(),
                dto.getDestination(),
                dto.getAvailableSeats(),
                dto.getStartDate(),
                dto.getStartTime()
        );
    }

    public static Reservation getReservation(ReservationDTO dto) {
        if (dto == null) return null;
        return new Reservation(
                dto.getId(),
                dto.getTripId(),
                dto.getNumeClient(),
                dto.getNumSeats()
        );
    }

    // Lists
    public static List<TripDTO> getTripDTOList(List<Trip> trips) {
        if (trips == null) return null;
        List<TripDTO> result = new ArrayList<>();
        for (Trip trip : trips) {
            result.add(getTripDTO(trip));
        }
        return result;
    }

    public static List<Trip> getTripList(List<TripDTO> tripDTOs) {
        if (tripDTOs == null) return null;
        List<Trip> trips = new ArrayList<>();
        for (TripDTO dto : tripDTOs) {
            trips.add(getTrip(dto));
        }
        return trips;
    }

    public static List<ReservationDTO> getReservationDTOList(List<Reservation> reservations) {
        if (reservations == null) return null;
        List<ReservationDTO> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            result.add(getReservationDTO(reservation));
        }
        return result;
    }

    public static List<Reservation> getReservationList(List<ReservationDTO> reservationDTOs) {
        if (reservationDTOs == null) return null;
        List<Reservation> result = new ArrayList<>();
        for (ReservationDTO dto : reservationDTOs) {
            result.add(getReservation(dto));
        }
        return result;
    }
}
