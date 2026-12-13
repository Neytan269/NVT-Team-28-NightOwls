package rs.ac.uns.ftn.nightowls.onlykicks.dto.auth;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public class RegisterRequest {
    @NotBlank @Size(max = 80)
    private String firstName;

    @NotBlank @Size(max = 80)
    private String lastName;

    @NotBlank @Email @Size(max = 254)
    private String email;

    @NotBlank @Size(min = 8, max = 72)
    private String password;

    @NotBlank @Pattern(regexp = "^[0-9][0-9 -]{10,21}[0-9]$")
    private String mockCardNumber;

    @NotNull @DecimalMin("0.01")
    private BigDecimal transactionLimit = new BigDecimal("5000.00");

    @NotNull
    private MultipartFile profileImage;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getMockCardNumber() { return mockCardNumber; }
    public void setMockCardNumber(String mockCardNumber) { this.mockCardNumber = mockCardNumber; }
    public BigDecimal getTransactionLimit() { return transactionLimit; }
    public void setTransactionLimit(BigDecimal transactionLimit) { this.transactionLimit = transactionLimit; }
    public MultipartFile getProfileImage() { return profileImage; }
    public void setProfileImage(MultipartFile profileImage) { this.profileImage = profileImage; }
}
