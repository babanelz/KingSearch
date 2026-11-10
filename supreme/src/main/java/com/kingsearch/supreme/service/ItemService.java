package com.kingsearch.supreme.service;

import com.kingsearch.supreme.ItemRepository;
import com.kingsearch.supreme.model.Item;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Item saveItem(Item item) {
        System.out.println("Saving item with user ID: " +
                (item.getUser() == null ? "NULL" : item.getUser().getId()));

        return itemRepository.save(item);
    }

    public void deleteItem(Long id) {

        Item item = itemRepository.findById(id).orElse(null);

        if (item == null) {
            return;
        }

        String imagePath = item.getImagePath();

        // Delete the item from the database
        itemRepository.delete(item);

        // Delete the associated image from uploads
        if (imagePath != null && !imagePath.isBlank()) {

            String uploadDir =
                    System.getProperty("user.dir")
                            + File.separator
                            + "uploads";

            File imageFile = new File(uploadDir, imagePath);

            if (imageFile.exists()) {
                imageFile.delete();
            }
        }
    }

    public List<Item> searchByName(String name) {
        return itemRepository.findByNameContainingIgnoreCase(name);
    }


    public List<Item> findPossibleMatches(Item item) {

        if (item.getImei1() != null && !item.getImei1().isBlank()) {
            List<Item> matches = itemRepository.findByImei1OrImei2(
                    item.getImei1(),
                    item.getImei1());

            if (!matches.isEmpty()) {
                return matches;
            }
        }

        if (item.getImei2() != null && !item.getImei2().isBlank()) {
            List<Item> matches = itemRepository.findByImei1OrImei2(
                    item.getImei2(),
                    item.getImei2());

            if (!matches.isEmpty()) {
                return matches;
            }
        }

        if (item.getSerialNumber() != null && !item.getSerialNumber().isBlank()) {
            List<Item> matches =
                    itemRepository.findBySerialNumber(item.getSerialNumber());

            if (!matches.isEmpty()) {
                return matches;
            }
        }

        if (item.getChassisNumber() != null && !item.getChassisNumber().isBlank()) {
            List<Item> matches =
                    itemRepository.findByChassisNumber(item.getChassisNumber());

            if (!matches.isEmpty()) {
                return matches;
            }
        }

        return List.of();
    }

    public List<Item> searchByImei(String imei) {
        return itemRepository.findByImei1OrImei2(imei, imei);
    }

    public List<Item> searchBySerialNumber(String serialNumber) {
        return itemRepository.findBySerialNumber(serialNumber);
    }

    public List<Item> searchByChassisNumber(String chassisNumber) {
        return itemRepository.findByChassisNumber(chassisNumber);
    }

    public List<Item> searchByDocumentNumber(String documentNumber) {
        return itemRepository.findByDocumentNumber(documentNumber);
    }

    public List<Item> searchByCandidateNumber(String candidateNumber) {
        return itemRepository.findByCandidateNumber(candidateNumber);
    }

    public List<Item> getItemsByUserId(Long userId) {
        return itemRepository.findByUserId(userId);
    }
    public Item getItemById(Long id) {

        return itemRepository.findById(id).orElse(null);

    }
    public Item updateItem(Long id, Item updatedItem) {

        Item existingItem = itemRepository.findById(id).orElse(null);

        if (existingItem == null) {
            return null;
        }

        existingItem.setName(updatedItem.getName());
        existingItem.setDescription(updatedItem.getDescription());
        existingItem.setLocation(updatedItem.getLocation());
        existingItem.setStatus(updatedItem.getStatus());

        if (updatedItem.getImagePath() != null) {
            existingItem.setImagePath(updatedItem.getImagePath());
        }

        // Keep the original owner
        existingItem.setUser(existingItem.getUser());

        return itemRepository.save(existingItem);
    }

    public List<Item> searchByPhoneIdentifiers(
            String imei1,
            String imei2,
            String serialNumber) {

        System.out.println("PHONE SEARCH IMEI1 = [" + imei1 + "]");
        System.out.println("PHONE SEARCH IMEI2 = [" + imei2 + "]");
        System.out.println("PHONE SEARCH SERIAL = [" + serialNumber + "]");

        if (!imei1.isEmpty() && !imei2.isEmpty() && !serialNumber.isEmpty()) {
            return itemRepository.findByImei1AndImei2AndSerialNumber(
                    imei1, imei2, serialNumber);
        }

        if (!imei1.isEmpty() && !serialNumber.isEmpty()) {
            return itemRepository.findByImei1AndSerialNumber(
                    imei1, serialNumber);
        }

        if (!imei2.isEmpty() && !serialNumber.isEmpty()) {
            return itemRepository.findByImei2AndSerialNumber(
                    imei2, serialNumber);
        }

        if (!imei1.isEmpty()) {
            return itemRepository.findByImei1(imei1);
        }

        if (!imei2.isEmpty()) {
            return itemRepository.findByImei2(imei2);
        }

        if (!serialNumber.isEmpty()) {
            return itemRepository.findBySerialNumber(serialNumber);
        }

        return List.of();
    }

    public List<Item> searchByVehicleIdentifiers(
            String chassisNumber,
            String plateNumber) {

        if (!chassisNumber.isEmpty() && !plateNumber.isEmpty()) {
            return itemRepository.findByChassisNumberAndPlateNumber(
                    chassisNumber, plateNumber);
        }

        if (!chassisNumber.isEmpty()) {
            return itemRepository.findByChassisNumber(chassisNumber);
        }

        if (!plateNumber.isEmpty()) {
            return itemRepository.findByPlateNumber(plateNumber);
        }

        return List.of();
    }

    public List<Item> searchByDocumentIdentifiers(
            String documentNumber,
            String candidateNumber) {

        if (!documentNumber.isEmpty() && !candidateNumber.isEmpty()) {
            return itemRepository.findByDocumentNumberAndCandidateNumber(
                    documentNumber, candidateNumber);
        }

        return List.of();
    }
}