package com.zhimian.user.service;

import com.zhimian.user.entity.SeekerPrivacy;
import com.zhimian.user.entity.SeekerProfile;
import com.zhimian.user.mapper.SeekerPrivacyMapper;
import com.zhimian.user.mapper.SeekerProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final SeekerProfileMapper profileMapper;
    private final SeekerPrivacyMapper privacyMapper;

    public ProfileService(SeekerProfileMapper profileMapper, SeekerPrivacyMapper privacyMapper) {
        this.profileMapper = profileMapper;
        this.privacyMapper = privacyMapper;
    }

    public SeekerProfile getProfile(Long userId) {
        SeekerProfile p = profileMapper.selectById(userId);
        if (p == null) {
            p = new SeekerProfile();
            p.setUserId(userId);
        }
        return p;
    }

    @Transactional
    public SeekerProfile updateProfile(Long userId, SeekerProfile req) {
        req.setUserId(userId);
        if (profileMapper.selectById(userId) == null) {
            profileMapper.insert(req);
        } else {
            profileMapper.updateById(req);
        }
        return getProfile(userId);
    }

    public SeekerPrivacy getPrivacy(Long userId) {
        SeekerPrivacy p = privacyMapper.selectById(userId);
        if (p == null) {
            p = new SeekerPrivacy();
            p.setUserId(userId);
            p.setResumePublic(false);
            p.setAllowContactView(false);
        }
        return p;
    }

    @Transactional
    public SeekerPrivacy updatePrivacy(Long userId, SeekerPrivacy req) {
        req.setUserId(userId);
        if (privacyMapper.selectById(userId) == null) {
            if (req.getResumePublic() == null) {
                req.setResumePublic(false);
            }
            if (req.getAllowContactView() == null) {
                req.setAllowContactView(false);
            }
            privacyMapper.insert(req);
        } else {
            privacyMapper.updateById(req);
        }
        return getPrivacy(userId);
    }
}