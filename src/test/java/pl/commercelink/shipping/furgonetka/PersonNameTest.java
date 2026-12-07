package pl.commercelink.shipping.furgonetka;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.text.Normalizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PersonNameTest {

    @ParameterizedTest
    @ValueSource(strings = {"Marcin Wójcik", "Zażółć Gęślą", "Jörg Müller", "Олена Шевченко", "Anna Kowalska-Nowak",
            "Sean O'Brien", "Jan Wój."})
    void aNameFurgonetkaAcceptsIsSentAsItIs(String name) {
        // when / then
        assertEquals(name, PersonName.clean(name));
    }

    @Test
    void aLetterTypedAsABaseLetterAndAnAccentBecomesOneLetter() {
        // given
        String decomposed = Normalizer.normalize("Marcin Wójcik", Normalizer.Form.NFD);

        // when
        String cleaned = PersonName.clean(decomposed);

        // then
        assertEquals("Marcin Wójcik", cleaned);
        assertEquals("Marcin Wójcik".length(), cleaned.length());
    }

    @Test
    void anAccentWithoutAComposedLetterIsDropped() {
        // when / then
        assertEquals("Marcin Womcik", PersonName.clean("Marcin Wom\u0303cik"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Marcin Wójcik 2          | Marcin Wójcik",
            "Jan Kowalski2            | Jan Kowalski",
            "Wójcik, Marcin           | Wójcik Marcin",
            "Marcin Wójcik (biuro)    | Marcin Wójcik biuro",
            "Marcin/Anna Wójcik       | Marcin Anna Wójcik",
            "Marcin & Anna Wójcik     | Marcin Anna Wójcik",
            "Marcin \"Wójt\" Wójcik   | Marcin Wójt Wójcik",
            "Marcin_Wójcik            | Marcin Wójcik",
            "Sean O’Brien             | Sean O'Brien",
            "Anna Kowalska–Nowak      | Anna Kowalska-Nowak"})
    void whatFurgonetkaRefusesIsTakenOut(String name, String expected) {
        // when / then
        assertEquals(expected, PersonName.clean(name));
    }

    @Test
    void invisibleCharactersAndOddSpacesDoNotSplitOrPadTheName() {
        // when / then
        assertEquals("Marcin Wójcik", PersonName.clean("\uFEFF  Marcin\u00A0\tWój\u200Bcik "));
    }

    @Test
    void aNameThatIsNotAFullOneGivesWayToTheCompany() {
        // when / then
        assertNull(PersonName.forAddress("Sklep 24", "Alfa 24 Sp. z o.o."));
        assertNull(PersonName.forAddress("Jan K2", "Alfa"));
        assertEquals("Jan Kowalski", PersonName.forAddress("Jan Kowalski 2", "Alfa"));
    }

    @Test
    void withoutACompanyTheNameIsSentEvenWhenFurgonetkaWillRefuseIt() {
        // when / then
        assertEquals("Sklep", PersonName.forAddress("Sklep 24", null));
        assertEquals("Jan K", PersonName.forAddress("Jan K2", " "));
    }

    @Test
    void aNameWithNothingLeftIsNotSent() {
        // when / then
        assertNull(PersonName.clean("123 / 45"));
        assertNull(PersonName.clean("  "));
        assertNull(PersonName.clean(null));
    }
}
