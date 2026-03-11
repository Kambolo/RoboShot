package com.kambolo.shotmachine.handler;

import com.kambolo.shotmachine.dto.PouringStatus;
import com.kambolo.shotmachine.exception.ESPException;
import com.kambolo.shotmachine.exception.SendingMessageException;
import com.kambolo.shotmachine.service.PouringService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
@RequiredArgsConstructor
public class ExceptionsHandler {

    private final PouringService pouringService;

    @ExceptionHandler(value= SendingMessageException.class)
    public String sendingMessageException(SendingMessageException e, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/";
    }

    @ExceptionHandler(value = ESPException.class)
    public String espException(ESPException e, RedirectAttributes redirectAttributes){
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/";
    }
 }
