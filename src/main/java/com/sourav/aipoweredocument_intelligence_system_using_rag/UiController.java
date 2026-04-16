package com.sourav.aipoweredocument_intelligence_system_using_rag;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class UiController {

    @GetMapping("/")
    public String home() {
        return "upload"; // MUST match file name
    }
    @GetMapping("/test-ui")
    @ResponseBody
    public String test() {
        return "UI Controller Working";
    }
}