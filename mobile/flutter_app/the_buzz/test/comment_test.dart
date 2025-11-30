
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:the_buzz/comment.dart';


//This test code references https://github.com/dart-lang/mockito/issues/199
class NavigateComment extends StatelessWidget {
  Widget screenToGo;
  Object arguments;

  NavigateComment({required this.screenToGo, required this.arguments});

  @override
  Widget build(BuildContext context) {
    Future.delayed(Duration.zero).then((value) {
      Navigator.push(context, MaterialPageRoute(
          builder: (BuildContext context) => screenToGo,
          settings: RouteSettings(
              arguments: arguments
          )));
    });
    return Container();
  }
}

void main() {
  group('Comment ', () {
    Future<void> _buildMainPage(WidgetTester tester) async {
      await tester.pumpWidget(MaterialApp(
          home: NavigateComment(
              screenToGo: Comment(),
              arguments: const { "text": "Test Message" }
          )
      ));
    }
    testWidgets('Page Exists', (WidgetTester tester, ) async {
      //Verify that the Comment Page does not yet exist
      expect(find.byType(Comment), findsNothing);
      //Go to the comments page
      await _buildMainPage(tester);
      await tester.pumpAndSettle();
      //Expect to be in the comments page
      expect(find.byType(Comment), findsOneWidget);
    });

    testWidgets('Box Exists with Button', (WidgetTester tester, ) async {
      // Verify that the form and button does not exist yet
      expect(find.byKey(const Key('CommentBox')), findsNothing);
      expect(find.byKey(const Key('PostCommentButton')), findsNothing);
      await _buildMainPage(tester);
      await tester.pumpAndSettle();
      // Verify that the form and button exists
      expect(find.byKey(const Key('CommentBox')), findsOneWidget);
      expect(find.byKey(const Key('PostCommentButton')), findsOneWidget);
    });

    testWidgets('Has the original message to comment under', (WidgetTester tester, ) async {
      await _buildMainPage(tester);
      await tester.pumpAndSettle();
      //Expect to find the message to be commented
      expect(find.text('Test Message'), findsOneWidget);
    });
  });
}

