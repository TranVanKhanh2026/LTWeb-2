package com.example.shop.service;

import com.example.shop.entity.MenuItem;
import com.example.shop.payloads.MenuItemDTO;
import com.example.shop.payloads.MenuItemRequestDTO;
import com.example.shop.payloads.reponse.MenuItemResponse;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface MenuItemService {
    MenuItemResponse getAllMenu(Integer pageNumber, Integer pageSize, String sortBy, String sorOrder);

    MenuItemDTO createMenuItem(MenuItemRequestDTO dto, List<MultipartFile> files);

    MenuItemDTO getOneMenu(Long id);

    MenuItemDTO updateMenu(Long id, MenuItemDTO menuItemDTO);

    String deleteMenu(Long id);

//    List<MenuItemDTO> getAllMenuItemByCategory(Long categoryId);

//    MenuItemDTO createMenuItem(MenuItemRequestDTO dto, List<MultipartFile> files);

}
