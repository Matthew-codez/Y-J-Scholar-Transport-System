package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Parent;

public class ParentFactory {
    public static Parent createParent(String name, String phoneNo, String email) {
        return new Parent(name, phoneNo, email);
    }
}
