package com.devconnect.DevConnect.api;

import com.devconnect.DevConnect.core.DeveloperInput;
import com.devconnect.DevConnect.core.DeveloperView;
import com.devconnect.DevConnect.core.Profiles;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.web.bind.annotation.RequestMethod.PATCH;
import static org.springframework.web.bind.annotation.RequestMethod.PUT;

@RestController
@RequestMapping("/api/v1/developers")
class DeveloperApi extends WriteErrors {
    private final Profiles profiles;

    DeveloperApi(Profiles profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    List<DeveloperView> all() {
        return profiles.list(null);
    }

    @GetMapping("/search")
    List<DeveloperView> matching(@RequestParam String skill) {
        return profiles.list(skill);
    }

    @GetMapping("/{id}")
    DeveloperView show(@PathVariable long id) {
        return profiles.one(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    DeveloperView register(@RequestBody DeveloperInput form) {
        return profiles.register(form);
    }

    @RequestMapping(path = "/{id}", method = {PUT, PATCH})
    DeveloperView update(@PathVariable long id, @RequestBody DeveloperInput form, HttpMethod method) {
        return profiles.edit(id, form, HttpMethod.PUT.equals(method));
    }

    @Override
    String duplicateMessage() {
        return "Another profile uses that email or phone number";
    }
}
