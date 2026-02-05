package com.hotelmanagement.service;

import com.hotelmanagement.entity.RoomType;
import java.util.List;

public interface RoomTypeService {
    void saveRoomType(RoomType roomType);
    List<RoomType> getAllRoomTypes();
    RoomType findRoomTypeById(int id);
    void deleteRoomTypeById(int id);
    boolean existsRoomType(RoomType roomType);
    boolean existsRoomTypeById(int id);
}
