package com.kambolo.shotmachine.service;

import com.kambolo.shotmachine.dto.PouringStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@Getter
@Setter
public class PouringService {
    private PouringStatus currentStatus = new PouringStatus();
}
