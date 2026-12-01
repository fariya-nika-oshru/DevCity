package com.devcity.domain.composite;

import com.devcity.domain.model.Developer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Composite pattern: Root Composite for a Developer's Home / Apartment.
 * Includes neighborhood district, privacy mode, owned cosmetics, and skill-shaped rooms.
 */
public class HomeComposite implements WorldComponent {
    private String id;
    private String name;
    private Developer owner;
    private String streetAddress;
    private int x;
    private int y;
    private String exteriorFacadeSprite;
    private final List<RoomComposite> rooms = new ArrayList<>();

    public HomeComposite(String id, String name, Developer owner, String streetAddress, int x, int y, String exteriorFacadeSprite) {
        this.id = id;
        this.name = name;
        this.owner = owner;
        this.streetAddress = streetAddress;
        this.x = x;
        this.y = y;
        this.exteriorFacadeSprite = exteriorFacadeSprite;
    }

    public void addRoom(RoomComposite room) {
        this.rooms.add(room);
    }

    public void removeRoom(RoomComposite room) {
        this.rooms.remove(room);
    }

    public List<RoomComposite> getRooms() {
        return rooms;
    }

    public Developer getOwner() { return owner; }
    public String getStreetAddress() { return streetAddress; }
    public String getExteriorFacadeSprite() { return exteriorFacadeSprite; }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getComponentType() { return "HOME"; }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() { return y; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = new HashMap<>();
        meta.put("id", id);
        meta.put("name", name);
        meta.put("type", getComponentType());
        meta.put("ownerId", owner.getId());
        meta.put("ownerName", owner.getDisplayName());
        meta.put("ownerUsername", owner.getUsername());
        meta.put("level", owner.getLevel().getTitle());
        meta.put("district", owner.getDistrict().name());
        meta.put("districtName", owner.getDistrict().getDisplayName());
        meta.put("privacy", owner.getPrivacy().name());
        meta.put("privacyLabel", owner.getPrivacy().getLabel());
        meta.put("ownedCosmetics", owner.getOwnedCosmetics());
        meta.put("streetAddress", streetAddress);
        meta.put("x", x);
        meta.put("y", y);
        meta.put("exteriorFacadeSprite", exteriorFacadeSprite);
        meta.put("rooms", rooms.stream().map(RoomComposite::toVisualMetadata).collect(Collectors.toList()));
        return meta;
    }
}
