package kr.hwkang.loawork.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("activeMenu", "statistics");
        model.addAttribute("title", "통계 - 로스트아크 레이드 매니저");
        return "statistics/dashboard";
    }
}
