package com.hello.echocare;

public class TestModel {
    private String testName;
    private int testIcon;
    private Class<?> testActivity;

    public TestModel(String testName, int testIcon, Class<?> testActivity) {
        this.testName = testName;
        this.testIcon = testIcon;
        this.testActivity = testActivity;
    }

    public String getTestName() { return testName; }
    public int getTestIcon() { return testIcon; }
    public Class<?> getTestActivity() { return testActivity; }
}
