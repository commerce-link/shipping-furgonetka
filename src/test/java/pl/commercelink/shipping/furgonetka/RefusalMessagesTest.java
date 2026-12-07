package pl.commercelink.shipping.furgonetka;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RefusalMessagesTest {

    @Test
    void aMessageNamesTheAddressAndTheFieldItIsAbout() {
        // given
        String body = "{\"errors\":[{\"path\":\"/receiver/name\",\"message\":\"Podane dane są za krótkie\","
                + "\"details\":\"\",\"code\":\"notSizeMin\"},"
                + "{\"path\":\"/receiver/phone\",\"message\":\"Numer kierunkowy nie zgadza się z wybranym krajem (PL).\"}]}";

        // when / then
        assertEquals(List.of("Odbiorca – imię i nazwisko: Podane dane są za krótkie",
                        "Odbiorca – telefon: Numer kierunkowy nie zgadza się z wybranym krajem (PL)."),
                RefusalMessages.of(body));
    }

    @Test
    void theSameMessageForSeveralPlacesIsGivenOnce() {
        // given
        String body = "{\"errors\":[{\"path\":\"/pickup/name\",\"message\":\"Tylko litery\"},"
                + "{\"path\":\"/sender/name\",\"message\":\"Tylko litery\"},"
                + "{\"path\":\"/parcels/0/width\",\"message\":\"Za duża\"},"
                + "{\"path\":\"/parcels/0/height\",\"message\":\"Za duża\"}]}";

        // when / then
        assertEquals(List.of("Adres odbioru – imię i nazwisko, Nadawca – imię i nazwisko: Tylko litery",
                        "Paczka 1 – szerokość, Paczka 1 – wysokość: Za duża"),
                RefusalMessages.of(body));
    }

    @Test
    void anUnknownOrMissingPathLeavesTheMessageAlone() {
        // given
        String body = "{\"errors\":[{\"message\":\"Nieprawidłowy kod pocztowy\"},"
                + "{\"path\":\"/additional_services/cod\",\"message\":\"Brak numeru konta\"},"
                + "{\"path\":\"/sender\",\"message\":\"Usługa niedostępna u tego przewoźnika\"},"
                + "{\"path\":\"/receiver/unknown\",\"message\":\"Coś nowego\"},"
                + "{\"path\":\"/x\"}]}";

        // when / then
        assertEquals(List.of("Nieprawidłowy kod pocztowy", "Brak numeru konta",
                        "Nadawca: Usługa niedostępna u tego przewoźnika", "Odbiorca: Coś nowego"),
                RefusalMessages.of(body));
    }

    @Test
    void aBodyThatIsNotFurgonetkasErrorListGivesNothing() {
        // when / then
        assertEquals(List.of(), RefusalMessages.of("<html>Bad Gateway</html>"));
        assertEquals(List.of(), RefusalMessages.of("{\"message\":\"x\"}"));
        assertEquals(List.of(), RefusalMessages.of("{\"errors\":\"x\"}"));
        assertEquals(List.of(), RefusalMessages.of(""));
        assertEquals(List.of(), RefusalMessages.of(null));
    }
}
