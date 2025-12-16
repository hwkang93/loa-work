package kr.hwkang.loawork.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activeMenu", "home");
        model.addAttribute("title", "홈 - 로스트아크 레이드 매니저");
        return "redirect:/characters";
    }
}
