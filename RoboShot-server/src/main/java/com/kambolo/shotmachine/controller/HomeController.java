package com.kambolo.shotmachine.controller;

import com.kambolo.shotmachine.dto.PouringStatus;
import com.kambolo.shotmachine.exception.SendingMessageException;
import com.kambolo.shotmachine.handler.ESPWebSocketHandler;
import com.kambolo.shotmachine.handler.FrontendWebSocketHandler;
import com.kambolo.shotmachine.service.PouringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ESPWebSocketHandler espWebSocketHandler;
    private final FrontendWebSocketHandler frontendWebSocketHandler;
    private final PouringService pouringService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("status", pouringService.getCurrentStatus());
        System.out.println(pouringService.getCurrentStatus().isActive());
        if(!model.containsAttribute("error")) {
            model.addAttribute("error", "");
        }

        return "home";
    }

    @PostMapping("/submit")
    public String submit(@ModelAttribute("status") PouringStatus submitStatus) throws Exception {
        PouringStatus currentStatus = pouringService.getCurrentStatus();

        if(!currentStatus.isEspStatus()){
            currentStatus.setActive(false);
            pouringService.setCurrentStatus(currentStatus);
            frontendWebSocketHandler.sendStatusToFrontend();
            return "redirect:/";
        }
        currentStatus.setActive(true);
        currentStatus.setAmount(submitStatus.getAmount());

        pouringService.setCurrentStatus(currentStatus);

        try{
            espWebSocketHandler.sendPourCommand();
            frontendWebSocketHandler.sendStatusToFrontend();
        } catch (Exception e) {
            throw new SendingMessageException(e.getMessage());
        }


        return "redirect:/";
    }

}
