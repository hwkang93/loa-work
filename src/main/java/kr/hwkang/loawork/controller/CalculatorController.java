package kr.hwkang.loawork.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/calculator")
public class CalculatorController {

    @GetMapping
    public String calculator(Model model) {
        model.addAttribute("activeMenu", "calculator");
        model.addAttribute("title", "레이드 계산기 - 로스트아크 레이드 매니저");
        return "raid/calculator";
    }
}
