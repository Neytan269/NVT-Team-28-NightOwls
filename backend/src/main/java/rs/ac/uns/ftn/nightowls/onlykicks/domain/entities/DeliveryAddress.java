package rs.ac.uns.ftn.nightowls.onlykicks.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Embeddable
public class DeliveryAddress {

    @NotBlank
    @Size(max = 160)
    @Column(name = "delivery_recipient", nullable = false, length = 160)
    private String recipientName;

    @NotBlank
    @Size(max = 240)
    @Column(name = "delivery_street", nullable = false, length = 240)
    private String street;

    @NotBlank
    @Size(max = 100)
    @Column(name = "delivery_city", nullable = false, length = 100)
    private String city;

    @NotBlank
    @Size(max = 24)
    @Column(name = "delivery_postal_code", nullable = false, length = 24)
    private String postalCode;

    @NotBlank
    @Size(max = 100)
    @Column(name = "delivery_country", nullable = false, length = 100)
    private String country;

    public DeliveryAddress() {
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
