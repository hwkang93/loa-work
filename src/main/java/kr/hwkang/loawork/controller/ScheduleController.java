package kr.hwkang.loawork.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/schedule")
public class ScheduleController {

    @GetMapping
    public String calendar(Model model) {
        model.addAttribute("activeMenu", "schedule");
        model.addAttribute("title", "일정 관리 - 로스트아크 레이드 매니저");
        return "schedule/calendar";
    }
}
