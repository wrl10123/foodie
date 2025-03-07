package com.imooc.service.impl.center;

import com.imooc.repo.UsersRepository;
import com.imooc.repo.mapper.UsersMapper;
import com.imooc.repo.pojo.Users;
import com.imooc.repo.pojo.bo.center.CenterUserBO;
import com.imooc.service.center.CenterUserService;
import com.imooc.utils.MD5Utils;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
        usersMapper.updateByPrimaryKeySelective(updateUser);

        return queryUserInfo(userId);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Users updateUserFace(String userId, String faceUrl) {
        Users updateUser = new Users();
        updateUser.setId(userId);
        updateUser.setFace(faceUrl);
        updateUser.setUpdatedTime(new Date());
        usersMapper.updateByPrimaryKeySelective(updateUser);
        return queryUserInfo(userId);
    }


    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public Boolean updateUserPassword(String userId, String oldPassword, String newPassword) {
        Users selectUser = new Users();
        selectUser.setId(userId);
        selectUser.setPassword(MD5Utils.getMD5Str(oldPassword));
        Users users = usersMapper.selectOne(selectUser);
        if (users != null) {
            //更新密码
            users.setPassword(MD5Utils.getMD5Str(newPassword));
            users.setUpdatedTime(new Date());
            int status = usersMapper.updateByPrimaryKeySelective(users);
            return status == 1 ? true : false;
        }
        return false;
    }

}
