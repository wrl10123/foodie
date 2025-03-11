package com.wrl.ccc.controller;

import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.UserAddressBO;
import com.wrl.ccc.repo.pojo.UserAddress;
import com.wrl.ccc.service.AddressService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 地址管理
 */
@RestController
@RequestMapping("address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 查询收获地址
     */
    @PostMapping("list")
    public Result list(@RequestParam String userId) {
        if (StringUtils.isBlank(userId)) {
            return Result.errorMsg("");
        }
        List<UserAddress> list = addressService.queryAll(userId);
        return Result.ok(list);
    }

    /**
     * 添加收获地址
     */
    @PostMapping("add")
    public Result add(@RequestBody UserAddressBO userAddressBO) {
        Result result = checkAddressBo(userAddressBO);
        if (result.getStatus() != 200) {
            return result;
        }
        addressService.addUserAddress(userAddressBO);
        return Result.ok();
    }

    private Result checkAddressBo(UserAddressBO userAddressBO) {
        if (userAddressBO.getReceiver().length() > 16) {
            return Result.ok("收货人姓名不能太长");
        }
        if (userAddressBO.getMobile().length() != 11
                || checkEmailIsOk(userAddressBO.getMobile())) {
            return Result.ok("手机号格式不正确");
        }
        return Result.ok();
    }

    public static boolean checkEmailIsOk(String email) {
        boolean isMatch = true;
        if (!email.matches("[\\w\\.\\-]+@([\\w\\-]+\\.)+[\\w\\-]+")) {
            isMatch = false;
        }
        return isMatch;
    }

    /**
     * 修改收获地址
     */
    @PostMapping("update")
    public Result update(@RequestBody UserAddressBO userAddressBO) {
        Result result = checkAddressBo(userAddressBO);
        if (StringUtils.isBlank(userAddressBO.getAddressId())) {
            return Result.errorMsg("地址id不可为空");
        }
        if (result.getStatus() != 200) {
            return result;
        }
        addressService.updateUserAddress(userAddressBO);
        return Result.ok();
    }

    /**
     * 删除收获地址
     *
     * @param userId    用户id
     * @param addressId 收获地址id
     * @return
     */
    @PostMapping("delete")
    public Result delete(@RequestParam String userId,
                         @RequestParam String addressId) {
        if (StringUtils.isBlank(userId)
                || StringUtils.isBlank(addressId)) {
            return Result.errorMsg("");
        }
        addressService.delete(userId, addressId);
        return Result.ok();
    }

    /**
     * 设置默认地址
     *
     * @param userId    用户id
     * @param addressId 收获地址id
     * @return
     */
    @PostMapping("setDefalut")
    public Result setDefalut(@RequestParam String userId,
                             @RequestParam String addressId) {
        if (StringUtils.isBlank(userId)
                || StringUtils.isBlank(addressId)) {
            return Result.errorMsg("");
        }
        addressService.setDefalut(userId, addressId);
        return Result.ok();
    }

}
