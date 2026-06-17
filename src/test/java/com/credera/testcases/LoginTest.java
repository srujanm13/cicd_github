package com.credera.testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.credera.pageobjects.HomePage;

public class LoginTest extends BaseTest {

    @Test
    public void verifyValidUserLogin() {
        HomePage homePage = new HomePage(getDriver());

        homePage.login(getConfigReader().getProperty("username"), getConfigReader().getProperty("password"));

        Assert.assertEquals(homePage.getSuccessMessage(), "Logged In Successfully");
        Assert.assertTrue(homePage.isLogoutButtonDisplayed(), "Logout button should be displayed after valid login.");
    }

    @Test
    public void verifyInvalidUsernameLogin() {
        HomePage homePage = new HomePage(getDriver());

        homePage.login("invalidUser", getConfigReader().getProperty("password"));

        Assert.assertTrue(homePage.isErrorMessageDisplayed("Your username is valid!"),
                "Invalid username error message should be displayed.");
    }

    @Test
    public void verifyInvalidPasswordLogin() {
        HomePage homePage = new HomePage(getDriver());

        homePage.login(getConfigReader().getProperty("username"), "invalidPassword");

        Assert.assertTrue(homePage.isErrorMessageDisplayed("Your password is invalid!"),
                "Invalid password error message should be displayed.");
    }

    public void verifyValidUserLogin2() {
        HomePage homePage = new HomePage(getDriver());

        homePage.login(getConfigReader().getProperty("username"), getConfigReader().getProperty("password"));

        Assert.assertEquals(homePage.getSuccessMessage(), "Logged In Successfully");
        Assert.assertTrue(homePage.isLogoutButtonDisplayed(), "Logout button should be displayed after valid login.");
    }

}
