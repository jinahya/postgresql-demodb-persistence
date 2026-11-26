package com.github.jinahya.postgresql.demodb.persistence.mapped;

/*-
 * #%L
 * postgres-demonstration-persistence
 * %%
 * Copyright (C) 2026 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import com.github.jinahya.persistence.more.converter.jakartajson.JsonpAttributeConverter;
import com.github.jinahya.persistence.more.converter.javatime.ZoneIdStringAttributeConverter;
import com.github.jinahya.postgresql.demodb.persistence.LocalizedNameMapAttributeConverter;
import com.github.jinahya.postgresql.demodb.persistence.LocalizedNameUtils;
import com.github.jinahya.postgresql.demodb.persistence.PointAttributeConverter;
import jakarta.json.JsonObject;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TimeZone;
import java.util.function.Supplier;

/**
 * A mapped superclass which holds the mappings of the {@value MappedAirportData#TABLE_NAME} table,
 * <q>Airports (internal multilingual data)</q>.
 * <p>
 * The {@value MappedAirportData#COLUMN_NAME_AIRPORT_NAME},
 * {@value MappedAirportData#COLUMN_NAME_CITY} and {@value MappedAirportData#COLUMN_NAME_COUNTRY}
 * columns are {@code jsonb}, an object of one name per language, keyed {@code en}, {@code ru}, ...;
 * {@value MappedAirportData#COLUMN_NAME_AIRPORT_NAME} is mapped as a {@link JsonObject}, through a
 * {@link JsonpAttributeConverter.OfString.OfJsonObject}, and
 * {@value MappedAirportData#COLUMN_NAME_CITY} and {@value MappedAirportData#COLUMN_NAME_COUNTRY}
 * each as a map keyed by language, through a {@link LocalizedNameMapAttributeConverter}; each has
 * package-private accessors, and is read and written a name at a time, by the language of a
 * {@link Locale}. The
 * {@code airports} view, see {@link MappedAirport}, picks the session's language out of them.
 * <p>
 * The {@value MappedAirportData#COLUMN_NAME_COORDINATES} column is a {@code point}, which has no
 * type in Jakarta Persistence; it is mapped as a list of two {@link Double}s, the longitude as
 * {@code x} and the latitude as {@code y}, through a {@link PointAttributeConverter}.
 * <p>
 * Writing a text back, the names' or the point's, needs the driver to leave its type to the server,
 * {@code stringtype=unspecified} on the JDBC URL.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@MappedSuperclass
public abstract class MappedAirportData {

    /**
     * The name of the database schema which holds the {@value #TABLE_NAME} table. The value is
     * {@value}.
     */
    public static final String TABLE_SCHEMA = "bookings";

    /**
     * The name of the database table to which this class maps. The value is {@value}.
     */
    public static final String TABLE_NAME = "airports_data";

    // -------------------------------------------------------------------------------- airport_code

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute
     * maps. The value is {@value}.
     */
    public static final String COLUMN_NAME_AIRPORT_CODE = "airport_code";

    /**
     * The length of the {@value #COLUMN_NAME_AIRPORT_CODE} column. The value is {@value}.
     */
    public static final int COLUMN_LENGTH_AIRPORT_CODE = 3;

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_AIRPORT_CODE} column. The value
     * is {@value}.
     */
    public static final String ATTRIBUTE_NAME_AIRPORT_CODE = "airportCode";

    /**
     * The minimum size of the {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute. The value is
     * {@value}.
     */
    public static final int SIZE_MIN_AIRPORT_CODE = 0;

    /**
     * The maximum size of the {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute. The value is
     * {@value}.
     */
    public static final int SIZE_MAX_AIRPORT_CODE = COLUMN_LENGTH_AIRPORT_CODE;

    // -------------------------------------------------------------------------------- airport_name

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_AIRPORT_NAME} attribute
     * maps. The value is {@value}.
     */
    public static final String COLUMN_NAME_AIRPORT_NAME = "airport_name";

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_AIRPORT_NAME} column. The value
     * is {@value}.
     */
    public static final String ATTRIBUTE_NAME_AIRPORT_NAME = "airportName";

    // ---------------------------------------------------------------------------------------- city

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_CITY} attribute maps. The
     * value is {@value}.
     */
    public static final String COLUMN_NAME_CITY = "city";

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_CITY} column. The value is
     * {@value}.
     */
    public static final String ATTRIBUTE_NAME_CITY = "city";

    // ------------------------------------------------------------------------------------- country

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_COUNTRY} attribute maps.
     * The value is {@value}.
     */
    public static final String COLUMN_NAME_COUNTRY = "country";

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_COUNTRY} column. The value is
     * {@value}.
     */
    public static final String ATTRIBUTE_NAME_COUNTRY = "country";

    // --------------------------------------------------------------------------------- coordinates

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_COORDINATES} attribute
     * maps. The value is {@value}.
     */
    public static final String COLUMN_NAME_COORDINATES = "coordinates";

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_COORDINATES} column. The value
     * is {@value}.
     */
    public static final String ATTRIBUTE_NAME_COORDINATES = "coordinates";

    /**
     * The minimum size of the {@value #ATTRIBUTE_NAME_COORDINATES} attribute. The value is
     * {@value}.
     */
    public static final int SIZE_MIN_COORDINATES = PointAttributeConverter.SIZE;

    /**
     * The maximum size of the {@value #ATTRIBUTE_NAME_COORDINATES} attribute. The value is
     * {@value}.
     */
    public static final int SIZE_MAX_COORDINATES = PointAttributeConverter.SIZE;

    // ------------------------------------------------------------------------------------ timezone

    /**
     * The name of the table column to which the {@value #ATTRIBUTE_NAME_TIMEZONE} attribute maps.
     * The value is {@value}.
     */
    public static final String COLUMN_NAME_TIMEZONE = "timezone";

    /**
     * The name of the attribute which maps the {@value #COLUMN_NAME_TIMEZONE} column. The value is
     * {@value}.
     */
    public static final String ATTRIBUTE_NAME_TIMEZONE = "timezone";

    // ---------------------------------------------------------------------- STATIC_FACTORY_METHODS

    /**
     * Creates a new instance of a subclass, with the specified code.
     *
     * @param <T>          the type of the instance.
     * @param instantiator a supplier of a new, empty instance of {@code T}.
     * @param airportCode  a value for the {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute.
     * @return the instance supplied by {@code instantiator}, with its code set.
     * @throws NullPointerException if {@code instantiator} is {@code null}, or it supplies
     *                              {@code null}.
     */
    protected static <T extends MappedAirportData> T of(final Supplier<? extends T> instantiator,
                                                        final String airportCode) {
        Objects.requireNonNull(instantiator, "instantiator is null");
        final var instance =
                Objects.requireNonNull(instantiator.get(), "instantiator.get() is null");
        instance.setAirportCode(airportCode);
        return instance;
    }

    // -------------------------------------------------------------------------------- CONSTRUCTORS

    /**
     * Creates a new instance.
     */
    protected MappedAirportData() {
        super();
    }

    // ---------------------------------------------------------------------------- java.lang.Object

    @Override
    public final String toString() {
        return super.toString() + '{' +
               "airportCode=" + airportCode +
               ",airportName=" + airportName +
               ",city=" + city +
               ",country=" + country +
               ",coordinates=" + coordinates +
               ",timezone=" + timezone +
               '}';
    }

    /**
     * {@inheritDoc}
     *
     * @param obj {@inheritDoc}
     * @return {@inheritDoc}
     * @implSpec Equality is by the {@link Id @Id} attribute,
     *         {@value #ATTRIBUTE_NAME_AIRPORT_CODE}, alone.
     */
    @Override
    public final boolean equals(final Object obj) {
        if (!(obj instanceof MappedAirportData that)) {
            return false;
        }
        return Objects.equals(getAirportCode(), that.getAirportCode());
    }

    /**
     * {@inheritDoc}
     *
     * @return {@inheritDoc}
     * @implSpec The hash is over the {@link Id @Id} attribute, consistent with
     *         {@link #equals(Object)}.
     */
    @Override
    public final int hashCode() {
        return Objects.hashCode(getAirportCode());
    }

    // ---------------------------------------------------------------------------------- VALIDATION

    /**
     * Tests whether current value of {@value #ATTRIBUTE_NAME_COORDINATES} attribute is a
     * geolocation, as the column's comment says it holds: a longitude from {@code -180} to
     * {@code 180} and a latitude from {@code -90} to {@code 90}, inclusive.
     * <p>
     * No constraint of the schema requires it, so this method carries no constraint annotation; an
     * extending entity which wants it checked overrides it with
     * {@link jakarta.validation.constraints.AssertTrue @AssertTrue}.
     *
     * @return {@code true} if the longitude and the latitude are within their ranges, or the
     *         attribute, or either coordinate, is {@code null}, or the attribute has fewer than two
     *         coordinates; {@code false} otherwise.
     */
    protected boolean isCoordinatesInRange() {
        final var coordinates = getCoordinates();
        if (coordinates == null || coordinates.size() < SIZE_MIN_COORDINATES
            || coordinates.get(0) == null || coordinates.get(1) == null) {
            return true;
        }
        final double longitude = coordinates.get(0);
        final double latitude = coordinates.get(1);
        return longitude >= -180.0d && longitude <= 180.0d
               && latitude >= -90.0d && latitude <= 90.0d;
    }

    // --------------------------------------------------------------------------------- airportCode

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute.
     */
    public String getAirportCode() {
        return airportCode;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute with the specified
     * value.
     *
     * @param airportCode new value for {@value #ATTRIBUTE_NAME_AIRPORT_CODE} attribute.
     */
    protected void setAirportCode(final String airportCode) {
        this.airportCode = airportCode;
    }

    // --------------------------------------------------------------------------------- airportName

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_AIRPORT_NAME} attribute -- a {@code jsonb}
     * column, mapped as the names it holds, keyed by language.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_AIRPORT_NAME} attribute.
     * @see #getAirportName(Locale)
     */
    JsonObject getAirportName() {
        return airportName;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_AIRPORT_NAME} attribute with the specified
     * value.
     *
     * @param airportName new value for {@value #ATTRIBUTE_NAME_AIRPORT_NAME} attribute.
     * @see #setAirportName(Locale, String)
     */
    void setAirportName(final JsonObject airportName) {
        this.airportName = airportName;
    }

    /**
     * Returns the name of the airport in the specified language.
     *
     * @param language the language of the name.
     * @return the name of the airport in {@code language}; {@code null} if there is none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     */
    public String getAirportName(final String language) {
        return LocalizedNameUtils.get(getAirportName(), language);
    }

    /**
     * Returns the name of the airport in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the airport.
     * @return the name of the airport in the language of {@code locale}; {@code null} if there is
     *         none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #getAirportName(String)
     */
    public String getAirportName(final Locale locale) {
        return getAirportName(LocalizedNameUtils.language(locale));
    }

    /**
     * Replaces the name of the airport in the specified language with the specified value.
     *
     * @param language the language of the name.
     * @param name     the new name of the airport in {@code language}.
     * @throws NullPointerException     if {@code language} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @implNote The names are replaced with a new object, not changed in place, so that the
     *         change is seen as a change of the attribute.
     * @see #removeAirportName(String)
     */
    public void setAirportName(final String language, final String name) {
        setAirportName(LocalizedNameUtils.set(getAirportName(), language, name));
    }

    /**
     * Replaces the name of the airport in the language of the specified locale with the specified
     * value.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the airport.
     * @param name   the new name of the airport in the language of {@code locale}.
     * @throws NullPointerException     if {@code locale} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @see #setAirportName(String, String)
     */
    public void setAirportName(final Locale locale, final String name) {
        setAirportName(LocalizedNameUtils.language(locale), name);
    }

    /**
     * Removes the name of the airport in the specified language.
     *
     * @param language the language of the name.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @implNote The names are replaced with a new object, not changed in place, so that the
     *         change is seen as a change of the attribute; nothing is replaced when there was no
     *         name.
     */
    public String removeAirportName(final String language) {
        final var removed = getAirportName(language);
        if (removed != null) {
            setAirportName(LocalizedNameUtils.remove(getAirportName(), language));
        }
        return removed;
    }

    /**
     * Removes the name of the airport in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the airport.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #removeAirportName(String)
     */
    public String removeAirportName(final Locale locale) {
        return removeAirportName(LocalizedNameUtils.language(locale));
    }

    // ---------------------------------------------------------------------------------------- city

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_CITY} attribute -- a {@code jsonb} column,
     * mapped, through a {@link LocalizedNameMapAttributeConverter}, as the names it holds, keyed by
     * language.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_CITY} attribute.
     * @see #getCityName(Locale)
     */
    Map<String, String> getCity() {
        return city;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_CITY} attribute with the specified value.
     *
     * @param city new value for {@value #ATTRIBUTE_NAME_CITY} attribute.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute.
     * @see #setCityName(Locale, String)
     */
    void setCity(final Map<String, String> city) {
        this.city = city;
    }

    /**
     * Returns the name of the city in the specified language.
     *
     * @param language the language of the name.
     * @return the name of the city in {@code language}; {@code null} if there is none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     */
    public String getCityName(final String language) {
        LocalizedNameUtils.requireValidLanguage(language);
        return Optional.ofNullable(getCity()).map(v -> v.get(language)).orElse(null);
    }

    /**
     * Returns the name of the city in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the city.
     * @return the name of the city in the language of {@code locale}; {@code null} if there is
     *         none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #getCityName(String)
     */
    public String getCityName(final Locale locale) {
        return getCityName(LocalizedNameUtils.language(locale));
    }

    /**
     * Replaces the name of the city in the specified language with the specified value.
     *
     * @param language the language of the name.
     * @param name     the new name of the city in {@code language}.
     * @throws NullPointerException     if {@code language} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute.
     * @see #removeCityName(String)
     */
    public void setCityName(final String language, final String name) {
        LocalizedNameUtils.requireValidLanguage(language);
        final var city = new HashMap<>(Optional.ofNullable(getCity()).orElse(Map.of()));
        city.put(language, LocalizedNameUtils.requireValidName(name));
        setCity(city);
    }

    /**
     * Replaces the name of the city in the language of the specified locale with the specified
     * value.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the city.
     * @param name   the new name of the city in the language of {@code locale}.
     * @throws NullPointerException     if {@code locale} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @see #setCityName(String, String)
     */
    public void setCityName(final Locale locale, final String name) {
        setCityName(LocalizedNameUtils.language(locale), name);
    }

    /**
     * Removes the name of the city in the specified language.
     *
     * @param language the language of the name.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute; nothing is replaced when there was no
     *         name.
     */
    public String removeCityName(final String language) {
        final var removed = getCityName(language);
        if (removed != null) {
            final var city = new HashMap<>(getCity());
            city.remove(language);
            setCity(city);
        }
        return removed;
    }

    /**
     * Removes the name of the city in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the city.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #removeCityName(String)
     */
    public String removeCityName(final Locale locale) {
        return removeCityName(LocalizedNameUtils.language(locale));
    }

    // ------------------------------------------------------------------------------------- country

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_COUNTRY} attribute -- a {@code jsonb}
     * column, mapped, through a {@link LocalizedNameMapAttributeConverter}, as the names it holds,
     * keyed by language.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_COUNTRY} attribute.
     * @see #getCountryName(Locale)
     */
    Map<String, String> getCountry() {
        return country;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_COUNTRY} attribute with the specified
     * value.
     *
     * @param country new value for {@value #ATTRIBUTE_NAME_COUNTRY} attribute.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute.
     * @see #setCountryName(Locale, String)
     */
    void setCountry(final Map<String, String> country) {
        this.country = country;
    }

    /**
     * Returns the name of the country in the specified language.
     *
     * @param language the language of the name.
     * @return the name of the country in {@code language}; {@code null} if there is none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     */
    public String getCountryName(final String language) {
        LocalizedNameUtils.requireValidLanguage(language);
        return Optional.ofNullable(getCountry()).map(v -> v.get(language)).orElse(null);
    }

    /**
     * Returns the name of the country in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the country.
     * @return the name of the country in the language of {@code locale}; {@code null} if there is
     *         none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #getCountryName(String)
     */
    public String getCountryName(final Locale locale) {
        return getCountryName(LocalizedNameUtils.language(locale));
    }

    /**
     * Replaces the name of the country in the specified language with the specified value.
     *
     * @param language the language of the name.
     * @param name     the new name of the country in {@code language}.
     * @throws NullPointerException     if {@code language} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute.
     * @see #removeCountryName(String)
     */
    public void setCountryName(final String language, final String name) {
        LocalizedNameUtils.requireValidLanguage(language);
        final var country = new HashMap<>(Optional.ofNullable(getCountry()).orElse(Map.of()));
        country.put(language, LocalizedNameUtils.requireValidName(name));
        setCountry(country);
    }

    /**
     * Replaces the name of the country in the language of the specified locale with the specified
     * value.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the country.
     * @param name   the new name of the country in the language of {@code locale}.
     * @throws NullPointerException     if {@code locale} or {@code name} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}, or {@code name}
     *                                  is blank.
     * @see #setCountryName(String, String)
     */
    public void setCountryName(final Locale locale, final String name) {
        setCountryName(LocalizedNameUtils.language(locale), name);
    }

    /**
     * Removes the name of the country in the specified language.
     *
     * @param language the language of the name.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code language} is {@code null}.
     * @throws IllegalArgumentException if {@code language} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @implNote The names are replaced with a new map, not changed in place, so that the
     *         change is seen as a change of the attribute; nothing is replaced when there was no
     *         name.
     */
    public String removeCountryName(final String language) {
        final var removed = getCountryName(language);
        if (removed != null) {
            final var country = new HashMap<>(getCountry());
            country.remove(language);
            setCountry(country);
        }
        return removed;
    }

    /**
     * Removes the name of the country in the language of the specified locale.
     *
     * @param locale the locale whose {@link Locale#getLanguage() language} names the country.
     * @return the name removed; {@code null} if there was none.
     * @throws NullPointerException     if {@code locale} is {@code null}.
     * @throws IllegalArgumentException if the language of {@code locale} does not match
     *                                  {@link LocalizedNameUtils#REGEXP_LANGUAGE}.
     * @see #removeCountryName(String)
     */
    public String removeCountryName(final Locale locale) {
        return removeCountryName(LocalizedNameUtils.language(locale));
    }

    // --------------------------------------------------------------------------------- coordinates

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_COORDINATES} attribute -- a {@code point}
     * column, mapped as a list of two {@link Double}s, the longitude as {@code x} and the latitude
     * as {@code y}.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_COORDINATES} attribute.
     */
    public List<Double> getCoordinates() {
        return coordinates;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_COORDINATES} attribute with the specified
     * value.
     *
     * @param coordinates new value for {@value #ATTRIBUTE_NAME_COORDINATES} attribute.
     */
    public void setCoordinates(final List<Double> coordinates) {
        this.coordinates = coordinates;
    }

    // ------------------------------------------------------------------------------------ timezone

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute -- a {@code text} column
     * of a zone identifier, such as {@code Asia/Seoul}, mapped as a {@link ZoneId}.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute.
     */
    public ZoneId getTimezone() {
        return timezone;
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute with the specified
     * value.
     *
     * @param timezone new value for {@value #ATTRIBUTE_NAME_TIMEZONE} attribute.
     */
    public void setTimezone(final ZoneId timezone) {
        this.timezone = timezone;
    }

    /**
     * Returns current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute as a {@link TimeZone}.
     *
     * @return current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute as a {@link TimeZone};
     *         {@code null} if it is {@code null}.
     */
    @Transient
    public TimeZone getTimezoneAsTimeZone() {
        return Optional.ofNullable(getTimezone()).map(TimeZone::getTimeZone).orElse(null);
    }

    /**
     * Replaces current value of {@value #ATTRIBUTE_NAME_TIMEZONE} attribute with the specified
     * {@link TimeZone}.
     *
     * @param timezone new value for {@value #ATTRIBUTE_NAME_TIMEZONE} attribute, as a
     *                 {@link TimeZone}; may be {@code null}.
     */
    @Transient
    public void setTimezoneFromTimeZone(final TimeZone timezone) {
        setTimezone(Optional.ofNullable(timezone).map(TimeZone::toZoneId).orElse(null));
    }

    // ---------------------------------------------------------------------------------------------
    @Size(min = SIZE_MIN_AIRPORT_CODE, max = SIZE_MAX_AIRPORT_CODE)
    @NotNull
    @Id
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_AIRPORT_CODE,
            nullable = false,
            insertable = true,
            updatable = false,
            length = COLUMN_LENGTH_AIRPORT_CODE
    )
    private String airportCode;

    // ---------------------------------------------------------------------------------------------
    @NotNull
    @Convert(converter = JsonpAttributeConverter.OfString.OfJsonObject.class)
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_AIRPORT_NAME, nullable = false, insertable = true, updatable = true)
    private JsonObject airportName;

    // ---------------------------------------------------------------------------------------------
    @NotNull
    @Convert(converter = LocalizedNameMapAttributeConverter.class)
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_CITY, nullable = false, insertable = true, updatable = true)
    private Map<@NotBlank String, @NotBlank String> city;

    // ---------------------------------------------------------------------------------------------
    @NotNull
    @Convert(converter = LocalizedNameMapAttributeConverter.class)
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_COUNTRY, nullable = false, insertable = true, updatable = true)
    private Map<@NotBlank String, @NotBlank String> country;

    // ---------------------------------------------------------------------------------------------
    @Size(min = SIZE_MIN_COORDINATES, max = SIZE_MAX_COORDINATES)
    @NotNull
    @Convert(converter = PointAttributeConverter.class)
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_COORDINATES, nullable = false, insertable = true, updatable = true)
    private List<@NotNull Double> coordinates;

    // ---------------------------------------------------------------------------------------------
    @NotNull
    @Convert(converter = ZoneIdStringAttributeConverter.class)
    @Basic(optional = false)
    @Column(name = COLUMN_NAME_TIMEZONE, nullable = false, insertable = true, updatable = true)
    private ZoneId timezone;
}
