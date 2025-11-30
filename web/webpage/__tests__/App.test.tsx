import React from "react";
import { render, fireEvent } from "@testing-library/react";
import 'jest'
import {App} from "../App";

describe("<App />", () => {
  test("should display a blank login form, with remember me checked by default", async () => {
    render(<App />);

  });
});