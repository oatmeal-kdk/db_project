package kr.co.wikibook.final_pr.common.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaFallbackController {

    @GetMapping({
            "/",
            "/login",
            "/register",
            "/tournaments",
            "/tournaments/**",
            "/teams",
            "/teams/**",
            "/my",
            "/mypage"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
