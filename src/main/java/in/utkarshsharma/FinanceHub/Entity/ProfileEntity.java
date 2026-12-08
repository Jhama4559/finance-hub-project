package in.utkarshsharma.FinanceHub.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_profiles")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fullName;
    @Column(unique = true)
    private String email;
    private String password;
    private String profileImageUrl;

    //createdAt is a permanent fact so shouldn't be changed
    @Column(updatable = false) // includes in INSERT statements but never in UPDATE
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp //keeps updating as the changes are made
    private LocalDateTime updatedAt;
    private Boolean isActive;
    private String activationToken;

    // the account is not active until the user is verified using activationToken
    //why not private Boolean isActive = false? builder ignores it
    @PrePersist
    public void prePersist(){
        if(this.isActive == null){
            isActive = false; // default false turns to true when user verify the account using email
        }
    }
}
