package restfulbooker.models;

public record BookingDates(String checkin, String checkout) {

    public static BookingDates of(String checkin, String checkout) {
        return new BookingDates(checkin, checkout);
    }
}
