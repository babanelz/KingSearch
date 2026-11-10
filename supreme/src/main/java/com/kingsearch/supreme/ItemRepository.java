package com.kingsearch.supreme;

import com.kingsearch.supreme.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByNameContainingIgnoreCase(String name);

    List<Item> findBySerialNumber(String serialNumber);

    List<Item> findByChassisNumber(String chassisNumber);

    List<Item> findByImei1OrImei2(String imei, String imei1);
    List<Item> findByDocumentNumber(String documentNumber);

    List<Item> findByCandidateNumber(String candidateNumber);
    List<Item> findByUserId(Long userId);
    java.util.Optional<Item> findByIdAndUserId(Long itemId, Long userId);

    @Query("SELECT i FROM Item i WHERE i.imei1 = :imei1 AND i.imei2 = :imei2 AND i.serialNumber = :serialNumber")
    List<Item> findByImei1AndImei2AndSerialNumber(
            @Param("imei1") String imei1,
            @Param("imei2") String imei2,
            @Param("serialNumber") String serialNumber
    );

    List<Item> findByChassisNumberAndPlateNumber(
            String chassisNumber,
            String plateNumber
    );

    List<Item> findByDocumentNumberAndCandidateNumber(
            String documentNumber,
            String candidateNumber
    );

    List<Item> findByImei1(String imei1);

    List<Item> findByImei2(String imei2);

    List<Item> findByImei1AndSerialNumber(
            String imei1,
            String serialNumber);

    List<Item> findByImei2AndSerialNumber(
            String imei2,
            String serialNumber);

    List<Item> findByPlateNumber(String plateNumber);

}