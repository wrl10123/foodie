package com.wrl.ccc.service.impl.center;

import com.wrl.ccc.api.bo.center.CenterUserBO;
import com.wrl.ccc.core.utils.MD5Utils;
import com.wrl.ccc.repo.UsersRepository;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.center.CenterUserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@AllArgsConstructor
public class CenterUserServiceImpl implements CenterUserService {

    private final UsersRepository usersRepository;

    @Transactional(propagation = Propagation.SUPPORTS)
    @Override
    public Users queryUserInfo(String userId) {
        Users user = usersRepository.getById(userId);
        user.setPassword("");
        return user;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Users updateUserInfo(String userId, CenterUserBO centerUserBO) {
        Users updateUser = new Users();
        BeanUtils.copyProperties(centerUserBO, updateUser);
        updateUser.setId(userId);
        updateUser.setUpdatedTime(new Date());
        updateUser.setPassword(null);
        usersRepository.updateById(updateUser);

        return queryUserInfo(userId);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Users updateUserFace(String userId, String faceUrl) {
        Users updateUser = new Users();
        updateUser.setId(userId);
        updateUser.setFace(faceUrl);
        updateUser.setUpdatedTime(new Date());
        usersRepository.updateById(updateUser);
        return queryUserInfo(userId);
    }


    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Boolean updateUserPassword(String userId, String oldPassword, String newPassword) {
        Users users = usersRepository.lambdaQuery()
                .eq(Users::getId, userId)
                .eq(Users::getPassword, MD5Utils.getMD5Str(oldPassword))
                .one();
        if (users != null) {
            //更新密码
            users.setPassword(MD5Utils.getMD5Str(newPassword));
            users.setUpdatedTime(new Date());
            usersRepository.updateById(users);
            return true;
        }
        return false;
    }

}
