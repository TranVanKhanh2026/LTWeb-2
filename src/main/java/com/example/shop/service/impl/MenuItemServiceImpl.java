package com.example.shop.service.impl;

import com.example.shop.entity.Category;
import com.example.shop.entity.Image;
import com.example.shop.entity.MenuItem;
import com.example.shop.exception.APIException;
import com.example.shop.payloads.CategoryDTO;
import com.example.shop.payloads.MenuItemDTO;
import com.example.shop.payloads.MenuItemRequestDTO;
import com.example.shop.payloads.reponse.MenuItemResponse;
import com.example.shop.repository.CategoryRepo;
import com.example.shop.repository.ImageRepository;
import com.example.shop.repository.MenuItemRepo;
import com.example.shop.service.MenuItemService;
import com.example.shop.utils.TextNormalizer;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MenuItemServiceImpl implements MenuItemService {
    @Autowired
    private MenuItemRepo menuItemRepo;
    @Autowired
    private CategoryRepo categoryRepo;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private ImageRepository imageRepository;
    @Override
    public MenuItemResponse getAllMenu(Integer pageNumber, Integer pageSize, String sortBy, String sorOrder) {
        Sort sortByAndOrderBy = sortBy.equalsIgnoreCase("asc") ?
                Sort.by(sorOrder).ascending() : Sort.by(sorOrder);
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrderBy);
        Page<MenuItem> pageMenu = menuItemRepo.findAll(pageDetails);
        List<MenuItem> menu = pageMenu.getContent();
        if (menu.isEmpty()) {
            throw new APIException("Not found menu!");
        }
        List<MenuItemDTO>menuItemDTOS=menu.stream().map(m->{
            MenuItemDTO menuItemDTO=modelMapper.map(m,MenuItemDTO.class);
            return menuItemDTO;
        }).toList();
        MenuItemResponse menuItemResponse=new MenuItemResponse();
        menuItemResponse.setContent(menuItemDTOS);
        menuItemResponse.setPageNumber(pageMenu.getNumber());
        menuItemResponse.setPageSize(pageMenu.getSize());
        menuItemResponse.setTotalElement(pageMenu.getTotalElements());
        menuItemResponse.setTotalElement(pageMenu.getTotalElements());
        return menuItemResponse;
    }
    @Override
    public MenuItemDTO createMenuItem(MenuItemRequestDTO dto, List<MultipartFile> files){
        Category category=categoryRepo.findById(dto.getCategoryId()).orElseThrow(
                ()->new APIException("Category not found!"));
        MenuItem item=new MenuItem();
        item.setName(TextNormalizer.normalizeName(dto.getName()));
        item.setDescription(TextNormalizer.normalizeDescriptionAndNotification(dto.getDescription()));
        item.setPrice(dto.getPrice());
        item.setCategory(category);
        menuItemRepo.save(item);

        List<Image>images=new ArrayList<>();
        for (MultipartFile file:files){
            String url =fileStorageService.save(file);
            Image image=new Image();
            image.setImageUrl(url);
            image.setAltText(item.getName());
            image.setMenuItem(item);
            images.add(image);
        }
        imageRepository.saveAll(images);

        MenuItemDTO menuItemDTO=modelMapper.map(item,MenuItemDTO.class);
        return menuItemDTO;
    };
    @Override
    public String deleteMenu(Long id){
        MenuItem menuItemDB=menuItemRepo.findById(id).orElseThrow(()->new APIException("Not found menu item!"));
        menuItemRepo.deleteById(id);
        return "Delete Success!";
    }
    @Override
    public MenuItemDTO updateMenu(Long id, MenuItemDTO menuItemDTO){
        MenuItem menuItem=menuItemRepo.findById(id).orElseThrow(()->new APIException("Not found menu item!"));
        menuItem.setPrice(menuItemDTO.getPrice());
        menuItem.setName(TextNormalizer.normalizeName(menuItemDTO.getName()));
        menuItem.setDescription(TextNormalizer.normalizeDescriptionAndNotification(menuItemDTO.getDescription()));
        // Xử lý ảnh upload
        if (menuItemDTO.getFiles() != null && !menuItemDTO.getFiles().isEmpty()) {
            List<Image> newImages = new ArrayList<>();
            for (MultipartFile file : menuItemDTO.getFiles()) {
                String url = fileStorageService.save(file);  //  Lưu file
                Image image = new Image();
                image.setImageUrl(url); //  Save change
                image.setMenuItem(menuItem);
                image.setAltText(menuItemDTO.getName());
                newImages.add(image);
            }
            menuItem.setImages(newImages);
        }
        MenuItem menuItemDB=menuItemRepo.save(menuItem);
        return modelMapper.map(menuItemDB,MenuItemDTO.class);
    }
    @Override
    public MenuItemDTO getOneMenu(Long id){
        Optional<MenuItem>menuItem=menuItemRepo.findById(id);
        if (menuItem.isPresent()){
            MenuItem menuItem1=menuItem.get();
            return modelMapper.map(menuItem1,MenuItemDTO.class);
        }else {
            throw new APIException("Menu item not exception!");
        }
    }
}
