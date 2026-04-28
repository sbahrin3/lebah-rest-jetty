package demo.entity;

import java.time.Instant;

import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

public class AuditEntityListener {
	
	@PrePersist
    public void prePersist(Object entity) {
        if (entity instanceof Loan loan) {
            loan.setCreatedAt(Instant.now());
            loan.setCreatedBy(getCurrentUsername());  
        }
    }

    @PreUpdate
    public void preUpdate(Object entity) {
        if (entity instanceof Loan loan) {
            loan.setUpdatedAt(Instant.now());
            loan.setUpdatedBy(getCurrentUsername()); 
        }
    }

    private String getCurrentUsername() {
    	//this can be pull from somewhere else, eg. from Spring Security context
        return "admin"; 
    }

}
