package com.kingsearch.supreme.controller;

import com.kingsearch.supreme.model.Item;
import com.kingsearch.supreme.service.ItemService;
import org.springframework.web.bind.annotation.*;
import com.kingsearch.supreme.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }


    @GetMapping("/search")
    public List<Item> searchByName(@RequestParam String name) {
        return itemService.searchByName(name);
    }

    @GetMapping("/search/serial")
    public List<Item> searchBySerialNumber(@RequestParam String serialNumber) {
        return itemService.searchBySerialNumber(serialNumber);
    }

    @GetMapping("/search/chassis")
    public List<Item> searchByChassisNumber(@RequestParam String chassisNumber) {
        return itemService.searchByChassisNumber(chassisNumber);
    }


    @GetMapping("/search/candidate")
    public List<Item> searchByCandidateNumber(@RequestParam String candidateNumber) {
        return itemService.searchByCandidateNumber(candidateNumber);
    }

    @GetMapping("/search/imei")
    public List<Item> searchByImei(@RequestParam String imei) {
        return itemService.searchByImei(imei);
    }

    @GetMapping("/search/vehicle")
    public List<Item> searchByVehicle(
            @RequestParam String chassisNumber,
            @RequestParam String plateNumber) {

        return itemService.searchByVehicleIdentifiers(
                chassisNumber,
                plateNumber);
    }

    @GetMapping("/search/document")
    public List<Item> searchByDocument(
            @RequestParam String documentNumber,
            @RequestParam String candidateNumber) {

        return itemService.searchByDocumentIdentifiers(
                documentNumber,
                candidateNumber);
    }
    @GetMapping("/search/phone")
    public List<Item> searchByPhone(
            @RequestParam String imei1,
            @RequestParam String imei2,
            @RequestParam String serialNumber) {

        return itemService.searchByPhoneIdentifiers(
                imei1, imei2, serialNumber);
    }


    @GetMapping
    public Object getAllItems(HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null ||
                !"ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Administrator access required.");
        }

        return ResponseEntity.ok(itemService.getAllItems());
    }




    @PostMapping
    public Object createItem(@RequestBody Item item, HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        if (item.getStatus() == null ||
                java.util.Set.of("Lost", "Found", "Recovered")
                        .stream()
                        .noneMatch(s -> s.equalsIgnoreCase(item.getStatus().trim()))) {
            return ResponseEntity.badRequest()
                    .body("Please select a valid status: Lost, Found, or Recovered.");
        }

        if (item.getName() == null || item.getName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Please enter the item name.");
        }

        item.setStatus(item.getStatus().trim());

        item.setUser(loggedInUser);

        List<Item> matches = itemService.findPossibleMatches(item);

        Item savedItem = itemService.saveItem(item);

        if (!matches.isEmpty()) {
            return ResponseEntity.ok(
                    java.util.Map.of(
                            "savedItem", savedItem,
                            "possibleMatches", matches
                    )
            );
        }

        return ResponseEntity.ok(savedItem);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteItem(
            @PathVariable Long id,
            HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        Item item = itemService.getItemById(id);

        if (item == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Item not found.");
        }

        if (item.getUser() == null ||
                !item.getUser().getId().equals(loggedInUser.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not allowed to delete this report.");
        }

        itemService.deleteItem(id);

        return ResponseEntity.ok("Item deleted!");
    }


    @GetMapping("/{id}")
    public Item getItemById(@PathVariable Long id) {

        return itemService.getItemById(id);

    }

    @GetMapping("/{id}/edit")
    public ResponseEntity<Item> getItemForEdit(
            @PathVariable Long id,
            HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Item item = itemService.getItemById(id);

        if (item == null) {
            return ResponseEntity.notFound().build();
        }

        if (item.getUser() == null ||
                !item.getUser().getId().equals(loggedInUser.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(item);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateItem(@PathVariable Long id,
                                             @RequestBody Item updatedItem,
                                             HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        Item existingItem = itemService.getItemById(id);

        if (existingItem == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Item not found.");
        }

        if (existingItem.getUser() == null ||
                !existingItem.getUser().getId().equals(loggedInUser.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not allowed to edit this report.");
        }

        itemService.updateItem(id, updatedItem);

        return ResponseEntity.ok("Item updated successfully!");
    }
    @GetMapping("/update/{id}")
    public String updateItemEasy(@PathVariable Long id) {

        return "Update coming in next module.";
    }
    @GetMapping("/my-reports")
    public ResponseEntity<?> getMyReports(HttpSession session) {

        User loggedInUser =
                (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(401)
                    .body("Please log in first");
        }

        List<Item> items =
                itemService.getItemsByUserId(loggedInUser.getId());

        return ResponseEntity.ok(items);
    }



}