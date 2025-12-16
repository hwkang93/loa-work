package kr.hwkang.loawork.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/raids")
public class RaidController {

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activeMenu", "raid");
        model.addAttribute("title", "레이드 목록 - 로스트아크 레이드 매니저");
        return "raid/list";
    }
}
