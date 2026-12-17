package com.example.system_erp.client.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.system_erp.client.entity.Client;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface ClientRepository extends JpaRepository <Client, Integer> {

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Client> findLockedByIdAndStatusTrue(Integer id);


    interface CityFilterOptionProjection {
        String getState();
        String getCity();
        long getClientCount();
    }

    Optional<Client> findByCpfCnpj(String cpfCnpj); 
    Page<Client> findByStatus(Boolean status, Pageable pageable);
    long countByStatus(Boolean status);

    @Query("""
            select
                upper(trim(c.state)) as state,
                lower(trim(c.city)) as city,
                count(c.id) as clientCount
            from Client c
            where c.city is not null
              and trim(c.city) <> ''
              and c.state is not null
              and trim(c.state) <> ''
              and (:statesEmpty = true or upper(trim(c.state)) in :states)
              and (:status is null or c.status = :status)
            group by upper(trim(c.state)), lower(trim(c.city))
            order by upper(trim(c.state)) asc, lower(trim(c.city)) asc
            """)
    List<CityFilterOptionProjection> findCityFilterOptions(
            @Param("states") List<String> states,
            @Param("statesEmpty") boolean statesEmpty,
            @Param("status") Boolean status);
}
