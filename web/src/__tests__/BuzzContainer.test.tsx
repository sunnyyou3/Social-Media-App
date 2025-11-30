import React from "react";
import { render, fireEvent } from "@testing-library/react";
import "jest";
import BuzzPageManager from "../components/BuzzPageManager";
import BuzzContainer from "../components/BuzzContainer";
import BuzzDM from "../components/directmessages/BuzzDM";

describe("<BuzzContainer />", () => {
  test("Should render a BuzzContainer for the page", async () => {
    render(<BuzzContainer />);
  });
});

describe("<BuzzPageManager />", () => {
  test("Should render a BuzzPageManager for the page", async () => {
    render(<BuzzPageManager />);
  });
});

describe("<BuzzDM />", () => {
  test("Should render a BuzzDM for the page", async () => {
    render(<BuzzDM />);
  });
});
