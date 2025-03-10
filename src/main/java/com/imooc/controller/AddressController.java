package com.imooc.controller;

import com.imooc.repo.pojo.bo.UserAddressBO;
import com.imooc.service.AddressService;
import com.imooc.utils.IMOOCJSONResult;
import com.imooc.utils.MobileEmailUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 查询收获地址
     */
    @PostMapping("list")
    public IMOOCJSONResult list(@RequestParam String userId) {
        if (StringUtils.isBlank(userId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        List list = addressService.queryAll(userId);
        return IMOOCJSONResult.ok(list);
    }

    /**
     * 添加收获地址
     */
    @PostMapping("add")
    public IMOOCJSONResult add(@RequestBody UserAddressBO userAddressBO) {
        IMOOCJSONResult result = checkAddressBo(userAddressBO);
        if (result.getStatus() != 200) {
            return result;
        }
        addressService.addUserAddress(userAddressBO);
        return IMOOCJSONResult.ok();
    }

    private IMOOCJSONResult checkAddressBo(UserAddressBO userAddressBO) {
        if (userAddressBO.getReceiver().length() > 16) {
            return IMOOCJSONResult.ok("收货人姓名不能太长");
        }
        if (userAddressBO.getMobile().length() != 11
                || MobileEmailUtils.checkEmailIsOk(userAddressBO.getMobile())) {
            return IMOOCJSONResult.ok("手机号格式不正确");
        }
        return IMOOCJSONResult.ok();
    }

    /**
     * 修改收获地址
     */
    @PostMapping("update")
    public IMOOCJSONResult update(@RequestBody UserAddressBO userAddressBO) {
        IMOOCJSONResult result = checkAddressBo(userAddressBO);
        if (StringUtils.isBlank(userAddressBO.getAddressId())) {
            return IMOOCJSONResult.errorMsg("地址id不可为空");
        }
        if (result.getStatus() != 200) {
            return result;
        }
        addressService.updateUserAddress(userAddressBO);
        return IMOOCJSONResult.ok();
    }

    /**
     * 删除收获地址
     *
     * @param userId    用户id
     * @param addressId 收获地址id
     * @return
     */
    @PostMapping("delete")
    public IMOOCJSONResult delete(@RequestParam String userId,
                                  @RequestParam String addressId) {
        if (StringUtils.isBlank(userId)
                || StringUtils.isBlank(addressId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        addressService.delete(userId, addressId);
        return IMOOCJSONResult.ok();
    }

    /**
     * 设置默认地址
     *
     * @param userId    用户id
     * @param addressId 收获地址id
     * @return
     */
    @PostMapping("setDefalut")
    public IMOOCJSONResult setDefalut(@RequestParam String userId,
                                      @RequestParam String addressId) {
        if (StringUtils.isBlank(userId)
                || StringUtils.isBlank(addressId)) {
            return IMOOCJSONResult.errorMsg("");
        }
        addressService.setDefalut(userId, addressId);
        return IMOOCJSONResult.ok();
    }

}
