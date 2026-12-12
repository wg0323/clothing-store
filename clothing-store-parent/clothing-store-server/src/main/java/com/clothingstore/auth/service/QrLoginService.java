package com.clothingstore.auth.service;

import com.clothingstore.auth.model.QrExchangeResult;
import com.clothingstore.auth.vo.QrScanVO;
import com.clothingstore.auth.vo.QrSessionCreatedVO;
import com.clothingstore.auth.vo.QrStatusVO;

public interface QrLoginService {

    QrSessionCreatedVO create(String ip, String userAgent);

    QrStatusVO status(String ticket, String secret);

    QrScanVO scan(String ticket, Long userId, String device, String ip);

    void confirm(String ticket, Long userId);

    void cancel(String ticket, Long userId);

    QrExchangeResult exchange(String ticket, String secret, String ip, String userAgent);
}
