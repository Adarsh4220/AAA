package com.business.repositories;




import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.business.entities.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUemail(String uemail);
}

